package com.mhs.WebCrawler.crawler.user;

import com.mhs.WebCrawler.crawler.user.helper.AdminDTO;
import com.mhs.WebCrawler.crawler.user.helper.UserDTO;

import java.util.List;
public interface UserService {

     User registerUser(UserDTO userDTO);

     void registerAdmin(AdminDTO adminDTO);

     void registerAdminIfNotExists(AdminDTO adminDTO);

     void registerUserIfNotExists(UserDTO userDTO);

     void updateUser(User user);

     User findById(String id);

     User findByUsername(String username);

     User findByMobileNumber(String mobileNumber);

     User findByWebsiteAddress(String baseURL);

     List<User> findAllByAccountStatus(String status);


     boolean existsByUsername(String username);

     boolean existsByWebsiteAddress(String baseURL);

     boolean existsByMobileNumber(String mobileNumber);

     long countByAccountStatus(String status);



}
