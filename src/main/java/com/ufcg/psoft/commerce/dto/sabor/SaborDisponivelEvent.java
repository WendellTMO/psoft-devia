package com.ufcg.psoft.commerce.dto.sabor;


import com.ufcg.psoft.commerce.model.Sabor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaborDisponivelEvent {
    private Sabor sabor;
}
