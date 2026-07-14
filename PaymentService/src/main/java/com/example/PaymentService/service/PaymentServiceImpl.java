package com.example.PaymentService.service;

import org.springframework.stereotype.Service;

import com.example.PaymentService.Dto.PaymentRequest;
import com.example.PaymentService.Dto.PaymentResponse;
import com.example.PaymentService.Entity.Payment;
import com.example.PaymentService.Entity.PaymentStatus;
import com.example.PaymentService.Repository.PaymentRepo;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl {
	
	private final PaymentRepo prepo;
	
	
	@Transactional
	
	public PaymentResponse processResponse(PaymentRequest request, String idempotencyKey) {
		
		Payment existingpayment=prepo.findByIdempotencyKey(idempotencyKey).orElse(null);
		 if (existingpayment != null) {

	            boolean sameRequest =
	                    existingpayment.getProductId()
	                            .equals(request.getProductId())
	                    &&
	                    existingpayment.getQuantity()
	                            .equals(request.getQuantity())
	                    &&
	                    existingpayment.getAmount()
	                            .compareTo(request.getAmount()) == 0;
		 
		 if (!sameRequest) {
             throw new RuntimeException(
                     "Idempotency key already used "
                     + "with different payment data"
             );
         }
		  return mapToResponse(existingpayment);
	}
	 if (request.getAmount() == null
             || request.getAmount().signum() <= 0) {
         throw new RuntimeException(
                 "Payment amount must be greater than zero"
         );
	 }
         Payment payment = new Payment();

         payment.setOrderReference(request.getOrderReference());
         payment.setProductId(request.getProductId());
         payment.setQuantity(request.getQuantity());
         payment.setAmount(request.getAmount());
         payment.setStatus(PaymentStatus.SUCCESS);
         payment.setIdempotencyKey(idempotencyKey);

         Payment savedPayment = prepo.save(payment);

         return mapToResponse(savedPayment);
     
     }

	
	   private PaymentResponse mapToResponse(Payment payment) {

	        return new PaymentResponse(payment.getId(),
	        		payment.getOrderReference(),
	        		payment.getAmount(),
	        		payment.getStatus(),
	        		payment.getIdempotencyKey()
	        		      		
	        );
	    }
	
	
	
}	



	