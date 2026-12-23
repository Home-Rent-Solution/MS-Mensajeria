package com.homerentsolution.msmensajeria.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Lo que MS-Mensajería necesita de un inquilino de MS-Inquilinos
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InquilinoDTO {
    private Long idInquilino;
    private String nombre;
    private String email;
    private boolean bloqueado;
}
