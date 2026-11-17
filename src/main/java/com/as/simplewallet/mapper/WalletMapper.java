package com.as.simplewallet.mapper;

import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.entity.WalletTransactionEntity;
import com.as.simplewallet.payload.response.TransactionResponseDTO;
import com.as.simplewallet.payload.response.WalletResponseDTO;
import com.as.simplewallet.util.MaskUtil;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", imports = MaskUtil.class)
public interface WalletMapper {

    @Mapping(target = "mobileNumber", source = "user.mobileNumber")
    WalletResponseDTO toWalletResponse(WalletEntity wallet);

    @Mapping(target = "senderName",
            expression = "java(transaction.getSenderWallet() == null ? null : transaction.getSenderWallet().getUser().getFirstName() + \" \" + transaction.getSenderWallet().getUser().getLastName())")
    @Mapping(target = "senderMobileNumber",
            expression = "java(transaction.getSenderWallet() == null ? null : MaskUtil.mobile(transaction.getSenderWallet().getUser().getMobileNumber()))")
    @Mapping(target = "receiverName",
            expression = "java(transaction.getReceiverWallet() == null ? null : transaction.getReceiverWallet().getUser().getFirstName() + \" \" + transaction.getReceiverWallet().getUser().getLastName())")
    @Mapping(target = "receiverMobileNumber",
            expression = "java(transaction.getReceiverWallet() == null ? null : MaskUtil.mobile(transaction.getReceiverWallet().getUser().getMobileNumber()))")
    @Mapping(target = "couponCode", ignore = true)
    @Mapping(target = "cashbackAmount", ignore = true)
    @Mapping(target = "cashbackReferenceNo", ignore = true)
    @Mapping(target = "bonusPoints", ignore = true)
    TransactionResponseDTO toTransaction(WalletTransactionEntity transaction);
}