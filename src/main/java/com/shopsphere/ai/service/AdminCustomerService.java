package com.shopsphere.ai.service;
import com.shopsphere.ai.exception.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shopsphere.ai.enums.AccountStatus;
import com.shopsphere.ai.dto.admin.CustomerResponse;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.Role;
import com.shopsphere.ai.repository.UserRepository;
import com.shopsphere.ai.mapper.CustomerMapper;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminCustomerService {

    private final UserRepository userRepository;
    private final CustomerMapper customerMapper;
    @Transactional(readOnly = true)
    public Page<CustomerResponse> getCustomers(Pageable pageable) {

        return userRepository.findByRole(Role.CUSTOMER, pageable)
        		.map(customerMapper::toResponse);
    }

    private CustomerResponse toResponse(User user) {

        return CustomerResponse.builder()
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .build();
    }
    
    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long userId) {
        return toResponse(getCustomerEntity(userId));
    }
    
    @Transactional
    public CustomerResponse blockCustomer(Long userId) {

        User user = getCustomerEntity(userId);

        if (user.getStatus() == AccountStatus.BLOCKED) {
            throw new BadRequestException(
                    "Customer account is already blocked"
            );
        }

        user.setStatus(AccountStatus.BLOCKED);
        user.invalidateSessions();

        return toResponse(user);
    }
    
    private User getCustomerEntity(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new BadRequestException("Customer not found")
                );

        if (user.getRole() != Role.CUSTOMER) {
            throw new BadRequestException("Customer not found");
        }

        return user;
    }
    
    
    @Transactional
    public CustomerResponse unblockCustomer(Long userId) {

        User user = getCustomerEntity(userId);

        if (user.getStatus() == AccountStatus.ACTIVE) {
            throw new BadRequestException(
                    "Customer account is already active"
            );
        }

        user.setStatus(AccountStatus.ACTIVE);
        user.invalidateSessions();

        return customerMapper.toResponse(user);
    }
}