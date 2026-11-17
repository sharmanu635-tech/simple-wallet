package com.as.simplewallet.service.impl;

import com.as.simplewallet.config.LockoutProperties;
import com.as.simplewallet.entity.LedgerEntryEntity;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.enums.UserRoleEnums;
import com.as.simplewallet.enums.UserStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.AdminMapper;
import com.as.simplewallet.mapper.StatementMapper;
import com.as.simplewallet.payload.response.AdminUserDetailResponseDTO;
import com.as.simplewallet.payload.response.AdminUserResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.repository.LedgerEntryRepository;
import com.as.simplewallet.repository.RefreshTokenRepository;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.repository.WalletRepository;
import com.as.simplewallet.service.AdminUserService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.PageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private static final Map<String, String> SORTABLE_FIELDS = Map.of(
            "userId", "userId",
            "firstName", "firstName",
            "lastName", "lastName",
            "status", "status",
            "createdAt", "createdAt"
    );

    private static final int MAX_SEARCH_LENGTH = 100;
    private static final char LIKE_ESCAPE = '\\';

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final LockoutProperties lockoutProperties;
    private final AdminMapper adminMapper;
    private final StatementMapper statementMapper;

    // ---------- search and view (normal users only) ----------

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<AdminUserResponseDTO> searchUsers(
            int page, int size, String sortBy, String sortDir, String search, UserStatusEnums status)
            throws WalletException {
        Pageable pageable = PageUtil.pageable(page, size, sortBy, sortDir, SORTABLE_FIELDS, "userId");
        String text = cleanSearch(search);

        // always only normal users, then one condition for each filter
        Specification<UserEntity> spec =
                (root, query, cb) -> cb.equal(root.get("role"), UserRoleEnums.USER);
        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (text != null) {
            String pattern = "%" + escapeLike(text.toLowerCase()) + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.<String>get("email")), pattern, LIKE_ESCAPE),
                    cb.like(root.<String>get("mobileNumber"), pattern, LIKE_ESCAPE),
                    cb.like(cb.lower(cb.concat(cb.concat(root.<String>get("firstName"), " "),
                            root.<String>get("lastName"))), pattern, LIKE_ESCAPE)));
        }

        Page<UserEntity> result = userRepository.findAll(spec, pageable);
        return PageUtil.toResponse(result, adminMapper.toUserResponseList(result.getContent()), sortBy);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminUserDetailResponseDTO getUser(Integer userId) throws WalletException {
        UserEntity user = findNormalUser(userId);
        Optional<WalletEntity> wallet = walletRepository.findByUser(user);

        List<LedgerEntryEntity> recent = wallet
                .map(ledgerEntryRepository::findTop5ByWalletOrderByCreatedAtDescLedgerIdDesc)
                .orElse(List.of());

        return AdminUserDetailResponseDTO.builder()
                .user(adminMapper.toUserResponse(user))
                .pinSet(user.getPinHash() != null)
                .hasWallet(wallet.isPresent())
                .walletActive(wallet.map(WalletEntity::isActive).orElse(false))
                .balance(wallet.map(WalletEntity::getBalance).orElse(BigDecimal.ZERO.setScale(2)))
                .rewardPoints(wallet.map(WalletEntity::getRewardPoints).orElse(0))
                .recentTransactions(statementMapper.toStatementEntries(recent))
                .build();
    }

    // ---------- block and unblock ----------

    // The user's refresh tokens are revoked. The access token stops working at once, because
    // the security filter only accepts ACTIVE users.
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminUserResponseDTO blockUser(Integer userId) throws WalletException {
        UserEntity target = findNormalUser(userId);

        if (target.getStatus() == UserStatusEnums.BLOCKED) {
            return adminMapper.toUserResponse(target);
        }

        target.setStatus(UserStatusEnums.BLOCKED);
        userRepository.save(target);
        refreshTokenRepository.revokeAllByUser(target);

        return adminMapper.toUserResponse(target);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminUserResponseDTO unblockUser(Integer userId) throws WalletException {
        UserEntity target = findNormalUser(userId);

        if (target.getStatus() != UserStatusEnums.BLOCKED) {
            return adminMapper.toUserResponse(target);
        }

        target.setStatus(UserStatusEnums.ACTIVE);
        target.setLockedAt(null);
        target.setRemainingLoginAttempts(lockoutProperties.getMaxLoginAttempts());
        userRepository.save(target);

        return adminMapper.toUserResponse(target);
    }

    // ---------- helpers ----------

    // an admin account looks the same as one that does not exist
    private UserEntity findNormalUser(Integer userId) throws WalletException {
        return userRepository.findById(userId)
                .filter(user -> user.getRole() == UserRoleEnums.USER)
                .orElseThrow(() -> GenericExceptions.userNotFound(userId));
    }

    // no search parameter means no search, but a search parameter that is blank is an error
    private String cleanSearch(String search) throws WalletException {
        if (search == null) {
            return null;
        }
        String text = search.trim();
        if (text.isEmpty()) {
            throw GenericExceptions.searchTextEmpty();
        }
        return text.length() > MAX_SEARCH_LENGTH ? text.substring(0, MAX_SEARCH_LENGTH) : text;
    }

    // the user's text must not work as a LIKE pattern
    private String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}