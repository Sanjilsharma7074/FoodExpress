package com.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignupForm {
  private String firstName;
  private String lastName;
  private String email;
  private String password;
  private String confirmPassword;
  private String phone;
  private String address;
  private String role = "USER";
}