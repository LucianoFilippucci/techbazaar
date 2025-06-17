package it.lucianofilippucci.techbazaar.services;

import it.lucianofilippucci.techbazaar.configuration.security.authentication.JwtUtil;
import it.lucianofilippucci.techbazaar.entities.*;
import it.lucianofilippucci.techbazaar.helpers.DTO.AddressRequest;
import it.lucianofilippucci.techbazaar.helpers.DTO.UserRequest;
import it.lucianofilippucci.techbazaar.helpers.GenerateOTP;
import it.lucianofilippucci.techbazaar.helpers.GenerateUUID;
import it.lucianofilippucci.techbazaar.helpers.LoginResponse;
import it.lucianofilippucci.techbazaar.helpers.ShaHash;
import it.lucianofilippucci.techbazaar.helpers.exceptions.*;
import it.lucianofilippucci.techbazaar.repositories.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.*;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UserSessionRepository userSessionRepository;
    private final JwtUtil jwtUtil;
    private final CartRepository cartRepository;
    private final UserAddressRepository addressRepository;

    private final MailerService mailerService;

    private final OTPRepository otpRepository;

    private final RolesRepository rolesRepository;

    private final UserReviewLikedRepository userReviewLikedRepository;
    private final WishlistRepository wishlistRepository;


    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, UserSessionRepository userSessionRepository, JwtUtil jwtUtil, CartRepository cartRepository, UserAddressRepository addressRepository, MailerService mailerService, OTPRepository otpRepository, RolesRepository rolesRepository, UserReviewLikedRepository userReviewLikedRepository, WishlistRepository wishlistRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userSessionRepository = userSessionRepository;
        this.jwtUtil = jwtUtil;
        this.cartRepository = cartRepository;
        this.addressRepository = addressRepository;
        this.mailerService = mailerService;
        this.otpRepository = otpRepository;
        this.rolesRepository = rolesRepository;
        this.userReviewLikedRepository = userReviewLikedRepository;
        this.wishlistRepository = wishlistRepository;
    }

    @Transactional
    public LoginResponse performLogin(String username, String password) throws UserNotExistsException {
        Authentication authentication = this.authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        username,
                        password
                )
        );
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        LoginResponse loginResponse = new LoginResponse();
        Optional<UserEntity> tmp = this.userRepository.findByUsername(username);
        if(tmp.isEmpty()) throw new UserNotExistsException("User not found");
        UserEntity user = tmp.get();

        UserSessionEntity userSession = new UserSessionEntity();
        userSession.setUser(user);
        userSession.setToken("");
        userSession.setRefreshToken("");
        userSession.setCreatedAt(OffsetDateTime.now());
        userSession.setUpdatedAt(OffsetDateTime.now());
        userSession.setDeviceName("");
        userSession.setRevoked(false);
        UserSessionEntity tmp2 = this.userSessionRepository.save(userSession);


        String token = jwtUtil.generateAccessToken(user, tmp2.getSessionId());
        String refreshToken = this.jwtUtil.generateRefreshToken(user, tmp2.getSessionId());
        String hashedToken = ShaHash.hash(refreshToken);
        String encoded = this.passwordEncoder.encode(hashedToken);

        tmp2.setToken(token);
        tmp2.setRefreshToken(encoded);
        tmp2.setUpdatedAt(OffsetDateTime.now());
        UserSessionEntity tmp3 = this.userSessionRepository.save(tmp2);

        loginResponse.setToken(token);
        loginResponse.setRefreshToken(refreshToken);
        return loginResponse;

    }

    @Transactional
    public LoginResponse refreshToken(String refreshToken) throws UserNotExistsException, LoginRequiredException, USerSessionNotFoundException {
        if(this.jwtUtil.validateRefreshToken(refreshToken)) {
            Optional<UserEntity> tmp = this.userRepository.findByUsername(this.jwtUtil.getRefreshTokenSubject(refreshToken));
            if(tmp.isEmpty()) throw new UserNotExistsException("User not found");
            UserEntity user = tmp.get();

            Long sessionId = this.jwtUtil.getSessionIdFromRefreshToken(refreshToken);
            Optional<UserSessionEntity> tmp2 = this.userSessionRepository.findById(sessionId);
            if(tmp2.isEmpty()) throw new USerSessionNotFoundException("Session not found");
            UserSessionEntity userSession = tmp2.get();

            String hashedToken = ShaHash.hash(refreshToken);

            if(this.passwordEncoder.matches(hashedToken, userSession.getRefreshToken())) {
                String newRefreshToken = this.jwtUtil.generateRefreshToken(user, sessionId);
                String newAccessToken = this.jwtUtil.generateAccessToken(user, sessionId);

                String newHashedToken = ShaHash.hash(newRefreshToken);
                String newEncoded = this.passwordEncoder.encode(newHashedToken);
                userSession.setRefreshToken(newEncoded);
                userSession.setToken(newAccessToken);
                userSession.setUpdatedAt(OffsetDateTime.now());
                UserSessionEntity tmp3 = this.userSessionRepository.save(userSession);

                LoginResponse loginResponse = new LoginResponse();
                loginResponse.setToken(newAccessToken);
                loginResponse.setRefreshToken(newRefreshToken);
                return loginResponse;
            }
        }
        throw new LoginRequiredException("Refresh token not valid");
    }

    @Transactional
    public boolean invalidateSession(Long sessionId) {
        Optional<UserSessionEntity> session = this.userSessionRepository.findBySessionId(sessionId);
        if(session.isEmpty()) return false;
        UserSessionEntity userSession = session.get();
        userSession.setUpdatedAt(OffsetDateTime.now());
        userSession.setRevoked(true);
        this.userSessionRepository.save(userSession);
        return true;
    }

    @Transactional
    public boolean newUser(UserRequest userRequest) {
        UserEntity user = new UserEntity();
        user.setEmail(userRequest.getEmail());
        user.setPassword(this.passwordEncoder.encode(userRequest.getPassword()));
        user.setUsername(userRequest.getUsername());

        Optional<RolesEntity> role = this.rolesRepository.findByName("USER");
        if(role.isEmpty()) {
            System.out.println("Role not found");
            return false;
        }

        Set<RolesEntity> rolesEntities = new HashSet<>();
        rolesEntities.add(role.get());
        user.setRoles(rolesEntities);
        user.setCartId("");

        user = this.userRepository.save(user);


        CartEntity cart = new CartEntity();
        cart.setCartId(GenerateUUID.generateUUID());
        cart.setCoupons(new ArrayList<>());
        cart.setCreatedAt(LocalDateTime.now());
        cart.setUsername(user.getUsername());
        cart.setUpdatedAt(LocalDateTime.now());
        cart.setProductsInCart(new ArrayList<>());
        cart = this.cartRepository.save(cart);

        user.setCartId(cart.getCartId());
        user = this.userRepository.save(user);

        UserReviewLikedEntity userReviewLiked = new UserReviewLikedEntity();
        userReviewLiked.setUsername(user.getUsername());
        userReviewLiked.setProductReviews(new ArrayList<>());
        this.userReviewLikedRepository.save(userReviewLiked);

        WishlistEntity wishlistEntity = new WishlistEntity();
        wishlistEntity.setProducts(new ArrayList<>());
        wishlistEntity.setAuctions(new ArrayList<>());
        wishlistEntity.setUser(user.getUsername());
        this.wishlistRepository.save(wishlistEntity);

        // LoginResponse loginResponse = performLogin(user.getUsername(), user.getPassword());
        return true;
    }

    @Transactional
    public boolean usernameExists(String username) {
        return this.userRepository.existsByUsername(username);
    }

    @Transactional
    public boolean emailExists(String email) {
        return this.userRepository.existsByEmail(email);
    }

    @Transactional
    public boolean upgradeToStore(String pIva, String username) throws UsernameNotFoundException, AlreadyAStoreException {
        Optional<UserEntity> tmp = this.userRepository.findByUsername(username);
        if(tmp.isEmpty()) throw new UsernameNotFoundException("User not found");
        UserEntity user = tmp.get();
        Optional<RolesEntity> rolesEntity = this.rolesRepository.findByName("STORE");
        if(rolesEntity.isEmpty()) throw new RuntimeException("Role not found");
        if(user.getRoles().contains(rolesEntity.get())) throw new AlreadyAStoreException("");

        if(pIva.length() != 11) throw new IllegalArgumentException("Partita Iva length should be 11");
        user.setPartitaIva(pIva);

        user.getRoles().add(rolesEntity.get());
        this.userRepository.save(user);
        return true;
    }

    @Transactional
    public AddressRequest newAddress(AddressRequest request, String jwt) throws UserNotExistsException {
        Optional<UserEntity> tmp = this.userRepository.findByUsername(jwtUtil.getUsernameFromAccessToken(jwt));
        if(tmp.isEmpty()) throw new UserNotExistsException("User not found");
        UserEntity user = tmp.get();

        UserAddressEntity userAddress = new UserAddressEntity();
        userAddress.setAddressName(request.getAddressName());
        userAddress.setAddress(request.getAddress());
        userAddress.setState(request.getState());
        userAddress.setUser(user);
        userAddress.setCity(request.getCity());
        userAddress.setCountry(request.getCountry());

        UserAddressEntity oldDefault = this.addressRepository.findByDefaultAddressIsTrue();
        if(oldDefault != null) {
            oldDefault.setDefaultAddress(false);
            this.addressRepository.save(oldDefault);
        }
        userAddress.setDefaultAddress(request.isDefault());

        userAddress = this.addressRepository.save(userAddress);
        user.getAddresses().add(userAddress);
        this.userRepository.save(user);
        request.setAddressId(userAddress.getId());
        return request;
    }

    @Transactional
    public List<AddressRequest> getAddressList(String jwt) throws UserNotExistsException {
        Optional<UserEntity> tmp = this.userRepository.findByUsername(jwtUtil.getUsernameFromAccessToken(jwt));
        if(tmp.isEmpty()) throw new UserNotExistsException("User not found");
        UserEntity user = tmp.get();
        List<AddressRequest> addresses = new ArrayList<>();

        user.getAddresses().forEach(address -> {
            addresses.add(this.addressEntityToDTO(address));
        });

        return addresses;
    }

    private AddressRequest addressEntityToDTO(UserAddressEntity userAddress) {
        AddressRequest address = new AddressRequest();
        address.setAddressName(userAddress.getAddressName());
        address.setAddress(userAddress.getAddress());
        address.setState(userAddress.getState());
        address.setAddressId(userAddress.getId());
        address.setCountry(userAddress.getCountry());
        address.setAddressName(userAddress.getAddressName());
        address.setDefault(userAddress.isDefaultAddress());
        return address;
    }

    @Transactional
    public AddressRequest updateAddress(Long addressId, AddressRequest request ,String jwt) throws UserNotExistsException {
        Optional<UserEntity> tmp = this.userRepository.findByUsername(jwtUtil.getUsernameFromAccessToken(jwt));
        if(tmp.isEmpty()) throw new UserNotExistsException("User not found");

        UserEntity user = tmp.get();
        Optional<UserAddressEntity> tmp2 = this.addressRepository.findById(addressId);
        if(tmp2.isEmpty()) throw new AddressNotExistsException("Address not found");
        UserAddressEntity userAddress = tmp2.get();

        userAddress.setAddressName(request.getAddressName());
        userAddress.setAddress(request.getAddress());
        userAddress.setState(request.getState());
        userAddress.setCountry(request.getCountry());
        userAddress.setAddressName(userAddress.getAddressName());
        userAddress.setDefaultAddress(request.isDefault());
        this.addressRepository.save(userAddress);
        user.getAddresses().forEach(address -> {
            if(address.getId() == userAddress.getId()) {
                address = userAddress;
            }else if(userAddress.isDefaultAddress() && address.isDefaultAddress())
                address.setDefaultAddress(false);
        });
        this.userRepository.save(user);
        return request;
    }

    @Transactional
    public void deleteAddress(Long addressId, String jwt) throws UserNotExistsException, AddressNotExistsException {
        Optional<UserEntity> tmp = this.userRepository.findByUsername(jwtUtil.getUsernameFromAccessToken(jwt));
        if(tmp.isEmpty()) throw new UserNotExistsException("User not found");
        UserEntity user = tmp.get();
        Optional<UserAddressEntity> tmp2 = this.addressRepository.findById(addressId);
        if(tmp2.isEmpty()) throw new AddressNotExistsException("Address not found");
        UserAddressEntity userAddress = tmp2.get();
        this.addressRepository.delete(userAddress);
        user.getAddresses().remove(userAddress);
        this.userRepository.save(user);
    }

    @Transactional
    public void setDefaultAddress(Long addressId, String jwt) throws UserNotExistsException, AddressNotExistsException {
        Optional<UserEntity> tmp = this.userRepository.findByUsername(jwtUtil.getUsernameFromAccessToken(jwt));
        if(tmp.isEmpty()) throw new UserNotExistsException("User not found");
        UserEntity user = tmp.get();

        UserAddressEntity oldDefault = this.addressRepository.findByDefaultAddressIsTrue();
        if(oldDefault != null) {
            oldDefault.setDefaultAddress(false);
            this.addressRepository.save(oldDefault);
        }
        user.getAddresses().forEach(address -> {
            if(oldDefault != null && Objects.equals(oldDefault.getId(), address.getId()))
                address.setDefaultAddress(false);
            else if(Objects.equals(address.getId(), addressId)) {
                address.setDefaultAddress(true);
                this.addressRepository.save(address);
            }
        });
        this.userRepository.save(user);
    }


    @Transactional
    public void requestMailChange(String userId) throws UserNotExistsException  {
        Optional<UserEntity> tmp = this.userRepository.findById(userId);
        if(tmp.isEmpty()) throw new UserNotExistsException("User not found");
        UserEntity user = tmp.get();

        OTPEntity otp = new OTPEntity();
        otp.setCreatedAt(LocalDateTime.now());
        otp.setUser(user);
        otp.setValid(true);
        otp.setOtp(GenerateOTP.generateOTP());
        otp.setExpiringAt(LocalDateTime.now().plusMinutes(30));
        otp = this.otpRepository.save(otp);

        this.mailerService.changeEmail(String.valueOf(otp.getOtp()), user.getUsername(), user.getEmail());
    }

    @Transactional
    public void changeEmail(String userId, String newEmail, String otp) throws UserNotExistsException, OTPNotFoundException, OTPExpiredException {
        Optional<UserEntity> tmp = this.userRepository.findById(userId);
        if(tmp.isEmpty()) throw new UserNotExistsException("User not found");
        UserEntity user = tmp.get();

        Optional<OTPEntity> tmp2 = otpRepository.findByOtpAndUser(Integer.parseInt(otp), user);
        if(tmp2.isEmpty()) throw new OTPNotFoundException("OTP not found");
        OTPEntity otpEntity = tmp2.get();

        if(otpEntity.getExpiringAt().isAfter(LocalDateTime.now())) {
            user.setEmail(newEmail);
            user = this.userRepository.save(user);
        } else {
            System.out.println("OTP EXPIRED");
            throw new OTPExpiredException("OTP expired");
        }
        otpEntity.setValid(false);
        otpEntity = this.otpRepository.save(otpEntity);
        OTPEntity finalOtpEntity = otpEntity;
        user.getOtps().forEach(otpEntity1 -> {
            if(otpEntity1.getId().equals(finalOtpEntity.getId()))
                otpEntity1.setValid(false);
        });

    }


    @Transactional
    public UserEntity getUser(String id) throws UserNotExistsException {
        Optional<UserEntity> tmp = this.userRepository.findById(id);
        if(tmp.isEmpty()) throw new UserNotExistsException("User not found");
        return tmp.get();
    }

}
