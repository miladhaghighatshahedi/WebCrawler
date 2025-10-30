package com.mhs.WebCrawler.crawler.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository("userRepository")
public interface UserRepository extends JpaRepository<User,String> {


   Optional<User> findByUsername(String username);

   Optional<User> findByMobileNumber(String mobileNumber);

   Optional<User> findByWebsiteAddress(String websiteAddress);

   List<User> findAllByAccountStatus(String accountStatus);

   @Query("SELECT CASE WHEN COUNT(u) > 0 THEN TRUE ELSE FALSE END FROM User u WHERE u.username = ?1")
   boolean existsByUsername(String username);

   @Query("SELECT CASE WHEN COUNT(u) > 0 THEN TRUE ELSE FALSE END FROM User u WHERE u.websiteAddress LIKE CONCAT('%', :url , '%' )")
   boolean existsByWebsiteAddress(String url);

   @Query("SELECT CASE WHEN COUNT(u) > 0 THEN TRUE ELSE FALSE END FROM User u WHERE u.mobileNumber = ?1")
   boolean existsByMobileNumber(String mobileNumber);

   long countByAccountStatus(String accountStatus);

}
