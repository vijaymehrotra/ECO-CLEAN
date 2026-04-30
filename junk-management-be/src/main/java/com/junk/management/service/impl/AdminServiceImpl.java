package com.junk.management.service.impl;

import com.junk.management.constant.AppConstants;
import com.junk.management.dto.JunkItemResponse;
import com.junk.management.dto.OrderDetailsResponseDto;
import com.junk.management.dto.OrderHistoryResponseDto;
import com.junk.management.dto.UserAddressDTO;
import com.junk.management.dto.UserDetailsDto;
import com.junk.management.dto.UserDetailsResponseDto;
import com.junk.management.dto.UserListDto;
import com.junk.management.exception.EntityNotFoundException;
import com.junk.management.exception.OrderNotFoundException;
import com.junk.management.model.Order;
import com.junk.management.model.Role;
import com.junk.management.model.Status;
import com.junk.management.model.User;
import com.junk.management.repo.AddressRepo;
import com.junk.management.repo.OrderMerchantMappingRepo;
import com.junk.management.repo.OrderRepo;
import com.junk.management.repo.UserRepo;
import com.junk.management.repo.UserSessionRepo;
import com.junk.management.service.AdminService;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@Secured("ROLE_ADMIN")
public class AdminServiceImpl implements AdminService {


  @Autowired
  private UserRepo userRepo;

  @Autowired
  private ProfileServiceImpl profileService;

  @Autowired
  private AddressRepo addressRepo;

  @Autowired
  private OrderRepo orderRepo;

  @Autowired
  private OrderMerchantMappingRepo orderMerchantMappingRepo;

  @Autowired
  private UserSessionRepo userSessionRepo;

  @Autowired
  private SesEmailService sesEmailService;

  @Override
  public Page<UserListDto> fetchUserList(Pageable pageable) {
    List<Role> RestrictedRoles = Arrays.asList(Role.ADMIN, Role.SUPER_ADMIN);
    Page<User> userPage = userRepo.findByRoleNotIn(RestrictedRoles, pageable);
    if (userPage.isEmpty()) {
      if (pageable.getPageNumber() > 0) {
        log.error(AppConstants.INVALID_PAGE_NUMBER);
        throw new NoSuchElementException(AppConstants.INVALID_PAGE_NUMBER);
      }
      return Page.empty();
    }
    log.info("User list fetched successfully");
    return userPage.map(
        user -> new UserListDto(user.getEmail(), user.getFirstName(), user.getLastName(),
            user.getRole()));
  }

  @Override
  public UserDetailsDto getUserDetails(String email) {
    User user = profileService.validateEmail(email);
    List<UserAddressDTO> addressDtoList = addressRepo.findByUser(user).stream()
        .map(address -> new UserAddressDTO(
            address.getAddressId(),
            address.getHouseNumber(),
            address.getLocality(),
            address.getStreet(),
            address.getCity(),
            address.getState(),
            address.getPinCode(),
            address.getCountry()
        ))
        .collect(Collectors.toList());
    log.info("User details fetched successfully");
    return new UserDetailsDto(user.getFirstName(), user.getLastName(), user.getEmail(),
        addressDtoList, user.getPhoneNumber());
  }

  @Transactional
  @Override
  public void removeUser(String email) {
    User user = profileService.validateEmail(email);
    if (!user.getIsActive()) {
      log.error(AppConstants.USER_NO_LONGER_EXISTS);
      throw new EntityNotFoundException(AppConstants.USER_NO_LONGER_EXISTS);
    }
    if (user.getRole().equals(Role.USER)) {
      List<User> merchants = orderRepo.findMerchantsByUserAndStatus(user, Status.ASSIGNED);
      orderRepo.cancelAssignedAndPendingOrdersByUserId(user.getUserId());
      for (User merchant : merchants) {
        sesEmailService.sendEmail(merchant.getEmail(), AppConstants.ORDER_CANCELLED_MAIL_SUBJECT,
            String.format(AppConstants.ORDER_CANCELLED_FOR_MERCHANT_MAIL, user.getEmail()));
      }
    } else if (user.getRole().equals(Role.MERCHANT)) {
      List<User> clients = orderRepo.findUsersByMerchantAndStatus(user, Status.ASSIGNED);
      orderRepo.cancelAssignedOrdersByMerchantId(user.getUserId());
      for (User client : clients) {
        sesEmailService.sendEmail(client.getEmail(), AppConstants.ORDER_CANCELLED_MAIL_SUBJECT,
            String.format(AppConstants.ORDER_CANCELLED_FOR_USER_MAIL_BODY, user.getEmail()));
      }
    } else {
      log.error(AppConstants.CANT_DEACTIVATE_ADMIN_ACCOUNT);
    }
    sesEmailService.sendEmail(user.getEmail(), AppConstants.ACCOUNT_REMOVAL_MAIL_SUBJECT,
        AppConstants.ACCOUNT_TERMINATION_MAIL_BODY);

    userSessionRepo.deleteByUserId(user.getUserId());
    user.setIsActive(false);
    user.setDeactivatedAt(LocalDate.now());
    log.info(AppConstants.USER_REMOVAL_SUCCESSFUL);
    userRepo.save(user);
  }

  @Override
  public Page<UserListDto> filterUserByRole(Role role, Pageable pageable) {
    if (role.equals(Role.ADMIN) || role.equals(Role.SUPER_ADMIN)) {
      log.error("Admin tried to fetch other admin or super Admin");
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, AppConstants.UNAUTHORIZED_ACTION);
    }
    Page<User> userPage = userRepo.findAllByRoleAndIsActive(role, true, pageable);
    if (userPage.isEmpty()) {
      if (pageable.getPageNumber() > 0) {
        log.error(AppConstants.INVALID_PAGE_NUMBER);
        throw new NoSuchElementException(AppConstants.INVALID_PAGE_NUMBER);
      }
      return Page.empty();
    }
    log.info("filtering user list on basis of role");
    return userPage.map(
        user -> new UserListDto(user.getEmail(), user.getFirstName(), user.getLastName(),
            user.getRole()));
  }

  @Override
  public Page<UserListDto> fetchByEmail(String email, Pageable pageable) {

    List<Role> restrictedRoles = Arrays.asList(Role.ADMIN, Role.SUPER_ADMIN);
    Page<User> userPage = userRepo.findByEmailContainingIgnoreCaseAndRoleNotIn(
        email, restrictedRoles, pageable);

    if (userPage.isEmpty()) {
      if (pageable.getPageNumber() > 0) {
        log.error(AppConstants.INVALID_PAGE_NUMBER);
        throw new NoSuchElementException(AppConstants.INVALID_PAGE_NUMBER);
      }
      return Page.empty();
    }
    return userPage.map(
        user -> new UserListDto(user.getEmail(), user.getFirstName(), user.getLastName(),
            user.getRole()));
  }

  @Override
  public Page<UserListDto> fetchDeletedUsers(Pageable pageable) {
    Page<User> userPage = userRepo.findAllByIsActive(false, pageable);
    if (userPage.isEmpty()) {
      if (pageable.getPageNumber() > 0) {
        log.error(AppConstants.INVALID_PAGE_NUMBER);
        throw new NoSuchElementException(AppConstants.INVALID_PAGE_NUMBER);
      }
      return Page.empty();
    }
    log.info("List of deleted user fetched");
    return userPage.map(
        user -> new UserListDto(user.getEmail(), user.getFirstName(), user.getLastName(),
            user.getRole()));
  }

  @Override
  public Page<OrderHistoryResponseDto> fetchOrderHistory(Pageable pageable) {
    Page<Order> orders = orderRepo.findAll(pageable);
    if (orders.isEmpty()) {
      if (pageable.getPageNumber() > 0) {
        log.error(AppConstants.INVALID_PAGE_NUMBER);
        throw new NoSuchElementException(AppConstants.INVALID_PAGE_NUMBER);
      }
      return Page.empty();
    }
    log.info("order history fetched");
    return orders.map(order -> new OrderHistoryResponseDto(order.getOrderId(), order.getStatus(),
        order.getOrderDate(), order.getTotalRewards()));
  }

  @Override
  public Page<OrderHistoryResponseDto> fetchFilteredOrders(Pageable pageable, String startDate,
      String endDate, Double minPrice, Double maxPrice, String status) {
    LocalDate dateStart =
        (startDate != null && !startDate.isEmpty()) ? LocalDate.parse(startDate) : null;
    LocalDate dateEnd =
        (endDate != null && !endDate.isEmpty()) ? LocalDate.parse(endDate) : null;
    Status statusStr =
        (status != null && !status.isEmpty()) ? Status.valueOf(status.toUpperCase()) : null;
    if (dateStart != null && dateEnd != null && dateStart.isAfter(dateEnd)) {
      throw new IllegalArgumentException(AppConstants.INVALID_DATE_RANGE);
    }
    if (dateEnd != null && dateEnd.isAfter(LocalDate.now())) {
      throw new IllegalArgumentException(AppConstants.INVALID_END_DATE);
    }
    if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
      throw new IllegalArgumentException(AppConstants.INVALID_PRICE_RANGE);
    }
    Page<Order> orders = orderRepo.fetchOrdersByDateAndPriceRangeAndStatus(pageable, dateStart,
        dateEnd, minPrice, maxPrice, statusStr);
    if (orders.isEmpty()) {
      if (pageable.getPageNumber() > 0) {
        log.error(AppConstants.INVALID_PAGE_NUMBER);
        throw new NoSuchElementException(AppConstants.INVALID_PAGE_NUMBER);
      }
      return Page.empty();
    }
    return orders.map(order -> new OrderHistoryResponseDto(order.getOrderId(), order.getStatus(),
        order.getOrderDate(), order.getTotalRewards()));
  }

  @Override
  public void unblockUser(String email) {
    User user = profileService.validateEmail(email);
    if (user.getIsActive()) {
      log.error(AppConstants.USER_ALREADY_EXISTS);
      throw new EntityNotFoundException(AppConstants.USER_ALREADY_EXISTS);
    }
    user.setIsActive(true);
    log.info(AppConstants.USER_UNBLOCKED);
    userRepo.save(user);
  }


  @Override
  public OrderDetailsResponseDto fetchSpecificOrderDetails(UUID orderId) {
    Order order = orderRepo.findById(orderId)
        .orElseThrow(() -> new OrderNotFoundException(AppConstants.ORDER_NOT_FOUND));

    Status currentStatus = order.getStatus();

    List<JunkItemResponse> junkItemResponses = order.getJunkItems().stream()
        .map(junkItem -> new JunkItemResponse(junkItem.getJunkType(), junkItem.getWeight(),
            junkItem.getUnitPrice(), junkItem.getEstimatedPrice()))
        .collect(Collectors.toList());

    UserAddressDTO addressDtoList = null;
    if (order.getAddressId() != null) {
      addressDtoList = addressRepo.findById(order.getAddressId())
          .map(address -> new UserAddressDTO(
              address.getAddressId(), address.getHouseNumber(), address.getLocality(),
              address.getStreet(), address.getCity(), address.getState(),
              address.getPinCode(), address.getCountry()))
          .orElse(null);
    }

    UserDetailsResponseDto userDetailsResponseDto = null;
    if (order.getUser() != null) {
      userDetailsResponseDto = new UserDetailsResponseDto(
          order.getUser().getFirstName(),
          order.getUser().getLastName(),
          order.getUser().getEmail(),
          order.getUser().getPhoneNumber()
      );
    }

    UserDetailsResponseDto merchantDetails = null;
    if (currentStatus == Status.ASSIGNED || currentStatus == Status.COMPLETED) {
      if (order.getMerchant() != null) {
        merchantDetails = new UserDetailsResponseDto(
            order.getMerchant().getFirstName(),
            order.getMerchant().getLastName(),
            order.getMerchant().getEmail(),
            order.getMerchant().getPhoneNumber()
        );
      }
    }

    return new OrderDetailsResponseDto(
        order.getOrderId(), order.getStatus(), order.getOrderDate(),
        order.getTotalRewards(), addressDtoList, junkItemResponses,
        userDetailsResponseDto, merchantDetails
    );
  }
}