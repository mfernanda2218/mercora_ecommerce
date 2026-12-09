package com.mercora.ecommerce.addresses.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AddressRequest {

    @NotBlank(message = "Rua é obrigatória")
    @Size(max = 255)
    private String street;

    @NotBlank(message = "Número é obrigatório")
    @Size(max = 20)
    private String number;

    @Size(max = 100)
    private String complement;

    @NotBlank(message = "Bairro é obrigatório")
    @Size(max = 100)
    private String neighborhood;

    @NotBlank(message = "Cidade é obrigatória")
    @Size(max = 100)
    private String city;

    @NotBlank(message = "Estado é obrigatório")
    @Size(max = 50)
    private String state;

    @NotBlank(message = "CEP é obrigatório")
    @Size(max = 20)
    private String zipCode;

    @Size(max = 50)
    private String country = "Brasil";
}
