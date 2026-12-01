package vn.rikkei.cinemabox.customer;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.ConflictException;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;
import vn.rikkei.cinemabox.common.ValidationException;
import vn.rikkei.cinemabox.common.ApiError;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
@Transactional(readOnly = true)
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        String fullName = request.fullName() == null ? "" : request.fullName().trim();
        String email = request.email() == null ? "" : request.email().trim();
        List<ApiError.FieldViolation> details = new ArrayList<>();
        if (fullName.isEmpty()) {
            details.add(new ApiError.FieldViolation("fullName", "fullName bắt buộc"));
        } else if (fullName.length() < 2 || fullName.length() > 80) {
            details.add(new ApiError.FieldViolation("fullName", "fullName phải từ 2 đến 80 ký tự"));
        }
        if (email.isEmpty()) {
            details.add(new ApiError.FieldViolation("email", "email bắt buộc"));
        } else if (email.length() > 150) {
            details.add(new ApiError.FieldViolation("email", "email tối đa 150 ký tự"));
        } else if (!Pattern.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$", email)) {
            details.add(new ApiError.FieldViolation("email", "email không đúng định dạng"));
        }
        if (request.phone() != null && !request.phone().matches("0\\d{9}")) {
            details.add(new ApiError.FieldViolation("phone", "phone phải gồm 10 chữ số và bắt đầu bằng 0"));
        }
        if (request.memberLevel() != null
                && !request.memberLevel().equals("STANDARD")
                && !request.memberLevel().equals("GOLD")) {
            details.add(new ApiError.FieldViolation("memberLevel", "memberLevel chỉ nhận STANDARD hoặc GOLD"));
        }
        if (!details.isEmpty()) {
            throw new ValidationException(details);
        }
        if (customerRepository.existsByEmail(email)) {
            throw new ConflictException("Email đã tồn tại");
        }
        Customer customer = new Customer();
        customer.setFullName(fullName);
        customer.setEmail(email);
        customer.setPhone(request.phone());
        customer.setMemberLevel(request.memberLevel() == null ? "STANDARD" : request.memberLevel());
        try {
            customerRepository.saveAndFlush(customer);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Email đã tồn tại");
        }
        return CustomerResponse.from(customer);
    }

    public CustomerResponse getById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng id=" + id));
        return CustomerResponse.from(customer);
    }

    public Page<CustomerResponse> list(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("email").ascending());
        return customerRepository.findAll(pageable).map(CustomerResponse::from);
    }
}
