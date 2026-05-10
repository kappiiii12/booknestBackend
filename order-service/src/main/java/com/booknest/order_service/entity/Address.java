package com.booknest.order_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Entity
@Table(name = "addresses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long addressId;

    private Long customerId;

    private String fullName;

    private String mobileNumber;

    private String flatNumber;

    private String city;

    private String pincode;

    private String state;
}