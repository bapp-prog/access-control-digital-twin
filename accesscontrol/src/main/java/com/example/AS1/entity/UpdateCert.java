package com.example.AS1.entity;

import lombok.Data;

@Data
public class UpdateCert {
    String name;

    String pk;

    String ctHash;

    String ctSignature;

    String ctOldHash;
}
