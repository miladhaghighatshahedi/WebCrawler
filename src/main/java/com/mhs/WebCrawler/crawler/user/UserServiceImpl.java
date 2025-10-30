package com.mhs.WebCrawler.crawler.user;

import com.mhs.WebCrawler.ai.exception.EntityNotFoundException;
import com.mhs.WebCrawler.crawler.exception.DuplicateEntityAlreadyExistsException;
import com.mhs.WebCrawler.crawler.user.helper.AdminDTO;
import com.mhs.WebCrawler.crawler.user.helper.UserDTO;
import com.mhs.WebCrawler.crawler.user.security.CustomArgon2PasswordEncoder;
import com.mhs.WebCrawler.crawler.user.security.role.UserRole;
import com.mhs.WebCrawler.crawler.user.security.role.UserRoleService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service("userService")
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final UserRoleService roleService;
    private final CustomArgon2PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           UserRoleService roleService,
                           CustomArgon2PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User registerUser(UserDTO dto){
        if(existsByUsername(dto.getUsername())){
            throw new DuplicateEntityAlreadyExistsException("duplicate user with this username:" + dto.getUsername() + " already exists! ");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        String encodedPassword = passwordEncoder.encode(dto.getPassword());
        user.setPassword(encodedPassword);
        user.setJoinDate(LocalDate.now());
        UserRole roleUser = roleService.findByName("ROLE_USER");
        user.getRoles().add(roleUser);
        return userRepository.save(user);
    }

    @Override
    public void registerAdmin(AdminDTO dto){
        if(existsByUsername(dto.getUsername())){
            throw new DuplicateEntityAlreadyExistsException("duplicate admin with this username:" + dto.getUsername() + " already exists! ");
        }
        User admin = new User();
        admin.setUsername(dto.getUsername());
        String encodedPassword = passwordEncoder.encode(dto.getPassword());
        admin.setPassword(encodedPassword);
        admin.setJoinDate(LocalDate.now());
        UserRole roleAdmin = roleService.findByName("ROLE_ADMIN");
        admin.getRoles().add(roleAdmin);
        userRepository.save(admin);
    }

    @Override
    public void registerAdminIfNotExists(AdminDTO adminDTO) {
        userRepository.findByUsername(adminDTO.getUsername())
                .orElseGet(() -> {
                    User admin = new User();
                    admin.setUsername(adminDTO.getUsername());
                    String encodedPassword = passwordEncoder.encode(adminDTO.getPassword());
                    admin.setPassword(encodedPassword);
                    admin.setJoinDate(LocalDate.now());
                    UserRole roleUser = roleService.findByName("ROLE_ADMIN");
                    admin.getRoles().add(roleUser);
                    return userRepository.save(admin);
                });
    }

    @Override
    public void registerUserIfNotExists(UserDTO userDTO) {
         userRepository.findByUsername(userDTO.getUsername())
                 .orElseGet(() -> {
                     User user = new User();
                     user.setUsername(userDTO.getUsername());
                     String encodedPassword = passwordEncoder.encode(userDTO.getPassword());
                     user.setPassword(encodedPassword);
                     user.setJoinDate(LocalDate.now());
                     UserRole roleUser = roleService.findByName("ROLE_USER");
                     user.getRoles().add(roleUser);
                     return userRepository.save(user);
                 });
    }

    @Override
    public void updateUser(User user) {
        User returnedUser = findById(user.getId());
        returnedUser.setAccountStatus(user.getAccountStatus());
        returnedUser.setCrawlingStrategy(user.getCrawlingStrategy());
        userRepository.save(user);
    }

    @Override
    public User findById(String id) {
        return userRepository.findById(id).orElseThrow((()-> new EntityNotFoundException("user with the given id: "+ id +" does not exists!")));
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new BadCredentialsException("invalid username or password!"));
    }

    @Override
    public User findByMobileNumber(String mobileNumber) {
        return userRepository.findByMobileNumber(mobileNumber).orElseThrow(()-> new EntityNotFoundException("user with the given mobile number: "+ mobileNumber +" does not exists!"));
    }

    @Override
    public User findByWebsiteAddress(String websiteAddress){
        return userRepository.findByWebsiteAddress(websiteAddress).orElseThrow((()-> new EntityNotFoundException("user with the given baseURL: "+ websiteAddress +" does not exists!")));
    }

    @Override
    public List<User> findAllByAccountStatus(String accountStatus) {
        return userRepository.findAllByAccountStatus(accountStatus);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByMobileNumber(String mobileNumber) {
        return userRepository.existsByMobileNumber(mobileNumber);
    }

    @Override
    public boolean existsByWebsiteAddress(String url) {
       return userRepository.existsByWebsiteAddress(url);
    }

    @Override
    public long countByAccountStatus(String accountStatus) {
        return userRepository.countByAccountStatus(accountStatus);
    }

}
