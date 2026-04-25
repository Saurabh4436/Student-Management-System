package com.ytseries.sms.entity;


import com.ytseries.sms.entity.enums.Status;
import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
public class Instructor {

    @Id
    private String instructorId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNo;

    @OneToOne
    private Department department;
    
    @Enumerated(EnumType.STRING)
    private Status status;


    @PrePersist
    public void prePersist(){
        this.instructorId = UUID.randomUUID().toString();
        this.setStatus(Status.ACTIVE);
    }
}
