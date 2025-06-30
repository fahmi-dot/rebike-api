package com.doaibu.rebikeapi.dto.request;

import lombok.Getter;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Getter
public class RegisterPartnerRequest {
    @NotBlank(message = "Nama depan tidak boleh kosong")
    private String firstName;

    private String lastName;

    @NotBlank(message = "Email tidak boleh kosong")
    @Email(message = "Format email tidak valid")
    private String email;

    @NotBlank(message = "Password tidak boleh kosong")
    @Size(min = 8, message = "Password minimal 8 karakter")
    private String password;

    @NotBlank(message = "Nomor telepon tidak boleh kosong")
    private String phoneNumber;

    @NotBlank(message = "Nama lokasi tidak boleh kosong")
    private String locationName;

    @NotBlank(message = "Nama pemilik rekening tidak boleh kosong")
    private String bankAccountName;

    @NotBlank(message = "Nomor rekening tidak boleh kosong")
    private String bankAccountNumber;

    @NotBlank(message = "Nama bank tidak boleh kosong")
    private String bankName;
}
