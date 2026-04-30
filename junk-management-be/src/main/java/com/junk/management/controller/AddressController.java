package com.junk.management.controller;

import com.junk.management.Security.CustomUserDetails;
import com.junk.management.constant.AppConstants;
import com.junk.management.dto.UserAddressDTO;
import com.junk.management.service.AddressService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/address")
public class AddressController {

  @Autowired
  private AddressService addressService;

  @PostMapping
  public ResponseEntity<String> addNewAddress(@Valid @RequestBody UserAddressDTO userAddressDTO,
      @AuthenticationPrincipal CustomUserDetails customUserDetails)
      throws Exception {
    addressService.addNewAddress(userAddressDTO, customUserDetails);
    return ResponseEntity.ok(AppConstants.ADDRESS_ADDED_MESSAGE);
  }

  @GetMapping
  public ResponseEntity<Page<UserAddressDTO>> getAddressList(
      @AuthenticationPrincipal CustomUserDetails customUserDetails, Pageable pageable) throws Exception {
    Page<UserAddressDTO> list = addressService.getAddressList(customUserDetails,pageable);
    return ResponseEntity.ok(list);
  }

  @DeleteMapping("/{addressId}")
  public ResponseEntity<String> deleteAddress(@PathVariable Long addressId,
      @AuthenticationPrincipal CustomUserDetails customUserDetails) throws Exception {
    addressService.deleteAddress(addressId, customUserDetails);
    return ResponseEntity.ok(AppConstants.ADDRESS_REMOVED_MESSAGE);
  }

  @PutMapping("/{addressId}")
  public ResponseEntity<String> updateCurrentAddress(@PathVariable Long addressId,
      @RequestBody UserAddressDTO userAddressDTO,
      @AuthenticationPrincipal CustomUserDetails customUserDetails) throws Exception {
    addressService.updateCurrentAddress(addressId, userAddressDTO, customUserDetails);
    return ResponseEntity.ok(AppConstants.ADDRESS_UPDATED_MESSAGE);
  }

  @PutMapping("/change-primary-address/{addressId}")
  public ResponseEntity<String> changePrimaryAddress(@PathVariable Long addressId,
      @AuthenticationPrincipal CustomUserDetails customUserDetails) {
    addressService.changePrimaryAddress(addressId, customUserDetails);
    return ResponseEntity.ok(AppConstants.PRIMARY_ADDRESS_CHANGED);
  }
}
