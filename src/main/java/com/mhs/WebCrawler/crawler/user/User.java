package com.mhs.WebCrawler.crawler.user;

import com.mhs.WebCrawler.crawler.user.security.role.UserRole;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;


@Entity
@Table(name = "tbl_user")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public class User {


    @Id
    @Column(name = "id" ,updatable = false, nullable = false, length = 36)
    private String id;

    private String username;

    @Column(nullable = false,length = 128)
    private String password;

    private LocalDate joinDate;

    private String websiteAddress;

    private String websiteName;


    private String accountStatus;

    private String crawlingStrategy;

    private String mobileNumber;

    private String emailContact;

    private String clientType;

    private String city;

    private String about;

    private String logoAddress;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "tbl_user_role",
            joinColumns = @JoinColumn(name="user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<UserRole> roles = new HashSet<>();

    @PrePersist
    public void generateIdIfNull(){
        if(this.id == null){
            this.id = UUID.randomUUID().toString();
        }
    }





}
