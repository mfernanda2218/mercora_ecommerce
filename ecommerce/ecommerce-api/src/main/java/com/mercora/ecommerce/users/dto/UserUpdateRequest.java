package com.mercora.ecommerce.users.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateRequest {

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 100)
    private String firstName;

    @NotBlank(message = "Sobrenome é obrigatório")
    @Size(max = 100)
    private String lastName;
}
