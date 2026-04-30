package com.eeg.dto;

import lombok.Data;

@Data
public class PasswordChangeDTO {
    private String password;
    private String confirmPassword;
}
