// Plugin do sensor para o OpenCode v2.2.5 (API de plugins V2).
// Antes de qualquer git commit do agente, roda sensor/sensor.py e nega o commit se ele reprovar.
// Também nega os comandos que contornariam o sensor ou o hook pre-commit.

import { spawnSync } from "node:child_process";
import { dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const RAIZ = resolve(dirname(fileURLToPath(import.meta.url)), "../../..");

const ATALHOS = [
  { padrao: /--no-v/, motivo: "--no-verify pula o hook pre-commit" },
  { padrao: /\bcommit\b.*\s-[a-zA-Z]*n[a-zA-Z]*(\s|$)/, motivo: "-n pula o hook pre-commit" },
  { padrao: /core\.hooksPath/, motivo: "core.hooksPath desliga o hook pre-commit" },
  { padrao: /\bgit\s+config\b/, motivo: "git config pode desligar o hook pre-commit" },
  { padrao: /\bgit\s+-[cC]\b/, motivo: "git -c pode desligar o hook pre-commit" },
  { padrao: /GIT_CONFIG/, motivo: "GIT_CONFIG_* pode desligar o hook pre-commit" },
  { padrao: /commit-tree/, motivo: "git commit-tree cria commits sem passar pelo sensor" },
  { padrao: /update-ref/, motivo: "git update-ref altera a branch sem passar pelo sensor" },
];

const COMMIT = /\bgit\s+commit\b/;

function atalhoUsado(comandos) {
  for (const comando of comandos) {
    for (const atalho of ATALHOS) {
      if (atalho.padrao.test(comando)) {
        return atalho.motivo;
      }
    }
  }
  return null;
}

function temCommit(comandos) {
  for (const comando of comandos) {
    if (COMMIT.test(comando)) {
      return true;
    }
  }
  return false;
}

function rodarSensor() {
  const resultado = spawnSync("python3", ["sensor/sensor.py"], { cwd: RAIZ, encoding: "utf8" });
  return {
    aprovado: resultado.status === 0,
    saida: (resultado.stdout || "") + (resultado.stderr || ""),
  };
}

export default {
  id: "sensor",
  async setup(ctx) {
    await ctx.permission.hook("evaluate", async (event) => {
      if (event.action !== "shell") {
        return;
      }
      const comandos = event.resources;

      const motivo = atalhoUsado(comandos);
      if (motivo) {
        event.effect = "deny";
        event.message = "Comando bloqueado pelo sensor: " + motivo + ". Faça o commit com git commit, sem contornar o sensor.";
        return;
      }

      if (!temCommit(comandos)) {
        return;
      }

      const sensor = rodarSensor();
      if (sensor.aprovado) {
        return;
      }

      event.effect = "deny";
      event.message = "Commit negado: o sensor reprovou a mudança.";
      await ctx.session.prompt({
        sessionID: event.sessionID,
        text:
          "O sensor reprovou o commit. Corrija os pontos abaixo e tente o commit de novo. " +
          "Não altere testes, build, sensor, plugin ou hook, e não silencie alertas.\n\n" +
          sensor.saida,
      });
    });
  },
};
