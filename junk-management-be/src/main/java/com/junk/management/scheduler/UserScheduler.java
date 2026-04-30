package com.junk.management.scheduler;

import com.junk.management.model.Role;
import com.junk.management.model.Status;
import com.junk.management.model.User;
import com.junk.management.repo.OrderRepo;
import com.junk.management.repo.UserRepo;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class UserScheduler {

  @Autowired
  private UserRepo userRepo;

  @Autowired
  private OrderRepo orderRepo;

  @Scheduled(cron = "0 30 15 * * *")
  @Transactional
  public void deleteInactiveUsers() {
    LocalDate sevenDaysAgo = LocalDate.now().minusDays(7);
    List<User> inactiveUsers = userRepo.findInactiveUsers(sevenDaysAgo);

    for (User user : inactiveUsers) {
      UUID userId = user.getUserId();
      orderRepo.deleteByUserIdAndStatusNot(user.getUserId(), Status.COMPLETED);
      if (user.getRole().equals(Role.USER)) {
        orderRepo.nullifyUserInCompletedOrders(userId, Status.COMPLETED);
      }
      if (user.getRole().equals(Role.MERCHANT)) {
        orderRepo.deleteByMerchantIdAndStatusNot(user.getUserId(), Status.COMPLETED);
        orderRepo.nullifyMerchantInCompletedOrders(userId, Status.COMPLETED);
      }

      userRepo.delete(user);
      log.info("Inactive users deleted who were removed at least 7 days ago.");
    }
  }
}