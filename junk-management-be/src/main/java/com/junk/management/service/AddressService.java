package com.junk.management.service;

import com.junk.management.Security.CustomUserDetails;
import com.junk.management.dto.UserAddressDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface AddressService {

  void addNewAddress(UserAddressDTO userAddressDTO, CustomUserDetails customUserDetails);

  Page<UserAddressDTO> getAddressList(CustomUserDetails customUserDetails, Pageable pageable);

  void deleteAddress(Long addressId, CustomUserDetails customUserDetails);

  void updateCurrentAddress(Long addressID, UserAddressDTO userAddressDTO,
      CustomUserDetails customUserDetails);

  void changePrimaryAddress(Long addressId, CustomUserDetails customUserDetails);
}
