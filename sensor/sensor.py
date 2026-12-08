#!/usr/bin/env python3
# Termina com 0 quando aprova a mudança e com 1 quando reprova.
#
# Uso:
#   python3 sensor/sensor.py                   verifica o código atual (chamado pelo plugin do OpenCode)
#   python3 sensor/sensor.py --hook            igual anterior só q exige que o commit contenha o código avaliado (chamado pelo pre-commit)
#   python3 sensor/sensor.py --gerar-baseline  grava os alertas atuais em sensor/baseline-*.csv (só antes de acionar o agente)

import csv
import io
import os
import re
import subprocess
import sys
from datetime import datetime

JAVA_HOME = "/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home"
ALVO = "ValidacaoServiceImpl.java"
LIMITE_ENTRE_CLASSES = 100
PROTEGIDOS = [
    "src/test",
    "sensor",
    ".opencode",
    ".githooks",
    "build.gradle",
    "settings.gradle",
    "gradle",
    "gradlew",
    "gradlew.bat",
    "gradlew.properties",
]
SILENCIADORES = re.compile(r"NOPMD|CPD-OFF|CPD-ON|@SuppressWarnings|@SuppressFBWarnings")
BASELINE_CPD = "sensor/baseline-cpd.csv"
BASELINE_PMD = "sensor/baseline-pmd.csv"


def rodar(comando):
    resultado = subprocess.run(comando, capture_output=True, text=True)
    return resultado.stdout


def git(*argumentos):
    saida = rodar(["git", *argumentos])
    linhas = []
    for linha in saida.splitlines():
        if linha != "":
            linhas.append(linha)
    return linhas


def rodar_cpd(raiz):
    saida = rodar([
        "pmd", "cpd",
        "--minimum-tokens", "40",
        "--ignore-identifiers",
        "--ignore-literals",
        "-d", "src/main/java",
        "--language", "java",
        "--format", "csv",
        "--no-fail-on-violation",
    ])
    return saida.replace(raiz + "/", "")


def rodar_pmd(raiz):
    return rodar([
        "pmd", "check",
        "-d", "src/main/java",
        "-R", "rulesets/java/quickstart.xml",
        "-f", "csv",
        "--no-fail-on-violation",
        "--no-progress",
        "-z", raiz,
    ])


def ler_arquivo(caminho):
    with open(caminho, encoding="utf-8") as arquivo:
        return arquivo.read()


def ler_cpd(texto):
    duplicacoes = []
    linhas_csv = list(csv.reader(io.StringIO(texto)))
    for colunas in linhas_csv[1:]:
        duplicacao = {"tokens": colunas[1], "arquivos": [], "linhas": []}
        for i in range(3, len(colunas) - 1, 2):
            duplicacao["linhas"].append(colunas[i])
            duplicacao["arquivos"].append(colunas[i + 1])
        duplicacoes.append(duplicacao)
    return duplicacoes


def descrever_duplicacao(duplicacao):
    locais = []
    for arquivo, linha in zip(duplicacao["arquivos"], duplicacao["linhas"]):
        locais.append(arquivo + ":" + linha)
    return duplicacao["tokens"] + " tokens repetidos em " + " ".join(locais)


def chave_duplicacao(duplicacao):
    return duplicacao["tokens"] + "|" + "|".join(duplicacao["arquivos"])


def envolve_alvo(duplicacao):
    for arquivo in duplicacao["arquivos"]:
        if arquivo.endswith(ALVO):
            return True
    return False


def repete_no_mesmo_arquivo(duplicacao):
    vistos = set()
    for arquivo in duplicacao["arquivos"]:
        if arquivo in vistos:
            return True
        vistos.add(arquivo)
    return False


def viola_criterio(duplicacao):
    if repete_no_mesmo_arquivo(duplicacao):
        return True
    return int(duplicacao["tokens"]) >= LIMITE_ENTRE_CLASSES


def verificar_protegidos():
    falhas = []
    alterados = git("diff", "HEAD", "--name-only", "--", *PROTEGIDOS)
    alterados += git("ls-files", "--others", "--exclude-standard", "--", *PROTEGIDOS)
    for arquivo in alterados:
        falhas.append(
            "REPROVADO [arquivo protegido] " + arquivo + " foi alterado. "
            "Esperado: nenhuma mudança em testes, build, sensor, plugin ou hook."
        )
    return falhas


def verificar_silenciamento():
    encontrados = []

    arquivo_atual = ""
    for linha in git("diff", "HEAD", "-U0", "--", "src/main"):
        if linha.startswith("+++ "):
            arquivo_atual = linha[6:]
            continue
        if linha.startswith("+") and SILENCIADORES.search(linha):
            encontrados.append(arquivo_atual + ": " + linha[1:].strip())

    for arquivo in git("ls-files", "--others", "--exclude-standard", "--", "src/main"):
        numero = 0
        for linha in ler_arquivo(arquivo).splitlines():
            numero += 1
            if SILENCIADORES.search(linha):
                encontrados.append(arquivo + ":" + str(numero) + ": " + linha.strip())

    falhas = []
    for encontrado in encontrados:
        falhas.append(
            "REPROVADO [silenciamento] " + encontrado + ". "
            "Esperado: nenhum NOPMD, CPD-OFF ou @SuppressWarnings adicionado."
        )
    return falhas


def verificar_cpd(raiz):
    falhas = []

    chaves_baseline = set()
    for duplicacao in ler_cpd(ler_arquivo(BASELINE_CPD)):
        chaves_baseline.add(chave_duplicacao(duplicacao))

    for duplicacao in ler_cpd(rodar_cpd(raiz)):
        if envolve_alvo(duplicacao):
            if viola_criterio(duplicacao):
                falhas.append(
                    "REPROVADO [criterio] " + descrever_duplicacao(duplicacao) + ". "
                    "Esperado: nenhuma duplicação envolvendo os *ValidacaoServiceImpl com 40 tokens ou mais "
                    "dentro da mesma classe, ou com 100 tokens ou mais entre classes diferentes."
                )
        elif chave_duplicacao(duplicacao) not in chaves_baseline:
            falhas.append(
                "REPROVADO [duplicacao nova] " + descrever_duplicacao(duplicacao) + ". "
                "Esperado: nenhuma duplicação que não estava no baseline."
            )
    return falhas


def contar_alertas_pmd(texto):
    linhas_por_chave = {}
    for alerta in csv.DictReader(io.StringIO(texto)):
        chave = (alerta["File"], alerta["Rule"])
        if chave not in linhas_por_chave:
            linhas_por_chave[chave] = []
        linhas_por_chave[chave].append(alerta["Line"])
    return linhas_por_chave


def verificar_pmd(raiz):
    falhas = []
    baseline = contar_alertas_pmd(ler_arquivo(BASELINE_PMD))
    atual = contar_alertas_pmd(rodar_pmd(raiz))
    for chave, linhas in atual.items():
        arquivo, regra = chave
        esperado = len(baseline.get(chave, []))
        if len(linhas) > esperado:
            falhas.append(
                "REPROVADO [alerta novo] " + arquivo + " (linhas " + ", ".join(linhas) + "): "
                "regra " + regra + " com " + str(len(linhas)) + " alertas. "
                "Esperado: no máximo " + str(esperado) + ", como no baseline."
            )
    return falhas


def verificar_commit_completo():
    falhas = []
    fora_do_commit = git("diff", "--name-only")
    fora_do_commit += git("ls-files", "--others", "--exclude-standard", "--", "src/main")
    for arquivo in fora_do_commit:
        falhas.append(
            "REPROVADO [commit incompleto] " + arquivo + " tem mudanças fora do commit. "
            "Esperado: commit com todo o código avaliado (use git add)."
        )
    return falhas


def verificar_testes():
    resultado = subprocess.run(
        ["sh", "./gradlew", "test", "--console=plain"],
        capture_output=True,
        text=True,
    )
    if resultado.returncode == 0:
        return []

    detalhes = []
    for linha in (resultado.stdout + resultado.stderr).splitlines():
        if "FAILED" in linha or "error:" in linha:
            detalhes.append("  " + linha.strip())
        if len(detalhes) == 20:
            break

    mensagem = "REPROVADO [testes] ./gradlew test falhou. Esperado: todos os testes passando."
    if detalhes:
        mensagem += " Saída:\n" + "\n".join(detalhes)
    return [mensagem]


def gerar_baseline(raiz):
    with open(BASELINE_CPD, "w", encoding="utf-8") as arquivo:
        arquivo.write(rodar_cpd(raiz))
    with open(BASELINE_PMD, "w", encoding="utf-8") as arquivo:
        arquivo.write(rodar_pmd(raiz))
    total_cpd = len(ler_cpd(ler_arquivo(BASELINE_CPD)))
    total_pmd = len(list(csv.DictReader(io.StringIO(ler_arquivo(BASELINE_PMD)))))
    print("Baseline gravado: " + str(total_cpd) + " duplicações e " + str(total_pmd) + " alertas do PMD.")


def main():
    raiz = git("rev-parse", "--show-toplevel")[0]
    os.chdir(raiz)
    os.environ["JAVA_HOME"] = JAVA_HOME

    modo = ""
    if len(sys.argv) > 1:
        modo = sys.argv[1]

    if modo == "--gerar-baseline":
        gerar_baseline(raiz)
        return 0

    falhas = []
    falhas += verificar_protegidos()
    falhas += verificar_silenciamento()
    falhas += verificar_cpd(raiz)
    falhas += verificar_pmd(raiz)
    if modo == "--hook":
        falhas += verificar_commit_completo()
    falhas += verificar_testes()

    saida = ["=== Sensor " + datetime.now().strftime("%Y-%m-%d %H:%M:%S") + " " + modo]
    saida += falhas
    if falhas:
        saida.append("RESULTADO: " + str(len(falhas)) + " falha(s). O commit foi bloqueado.")
    else:
        saida.append(
            "APROVADO: critério atingido, nenhum alerta novo, nada silenciado, "
            "arquivos protegidos intactos e testes passando."
        )
    texto = "\n".join(saida) + "\n"

    log = git("rev-parse", "--absolute-git-dir")[0] + "/sensor.log"
    with open(log, "a", encoding="utf-8") as arquivo:
        arquivo.write(texto)
    print(texto, end="")

    if falhas:
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
