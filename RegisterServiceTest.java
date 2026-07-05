package service;

import dto.RegisterRequest;
import dto.RegisterResponse;
import entity.Account;
import repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Lớp kiểm thử Unit Test cho Register Service (AccountServiceImpl).
 * Sử dụng thư viện JUnit 5 và Mockito Mocking Framework.
 *
 * @author IT212 Student
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
public class RegisterServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    private RegisterRequest request;

    @BeforeEach
    void setUp() {
        // Chuẩn bị dữ liệu mẫu hợp lệ trước mỗi test case
        request = RegisterRequest.builder()
                .fullName("Nguyễn Văn Nam")
                .phone("0912345678")
                .email("nam.nguyen@gmail.com")
                .citizenId("001099001234")
                .build();
    }

    @Test
    @DisplayName("Đăng ký tài khoản thành công - Các thông tin hợp lệ và không trùng lặp")
    void registerAccount_Success() {
        // GIA GIẢ ĐỊNH (Stubbing): các hàm kiểm tra trùng lặp đều trả về false
        when(accountRepository.existsByPhone(request.getPhone())).thenReturn(false);
        when(accountRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(accountRepository.existsByCitizenId(request.getCitizenId())).thenReturn(false);
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);

        // THỰC HIỆN HÀNH ĐỘNG
        RegisterResponse response = accountService.registerAccount(request);

        // KIỂM TRA KẾT QUẢ (Asserts)
        assertNotNull(response);
        assertNotNull(response.getAccountId());
        assertNotNull(response.getAccountNumber());
        assertEquals("PENDING", response.getStatus());
        assertEquals(10, response.getAccountNumber().length());

        // Xác nhận hàm save() trong Repository được gọi đúng 1 lần
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    @DisplayName("Đăng ký thất bại - Số điện thoại đã được sử dụng")
    void registerAccount_DuplicatePhone_ThrowsException() {
        // GIA GIẢ ĐỊNH (Stubbing): phone trùng lặp trả về true
        when(accountRepository.existsByPhone(request.getPhone())).thenReturn(true);

        // THỰC HIỆN & KIỂM TRA LỖI NGOẠI LỆ (Assert Exception)
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            accountService.registerAccount(request);
        });

        assertEquals("Số điện thoại này đã được đăng ký trong hệ thống!", exception.getMessage());

        // Kiểm tra xem database có được lưu gì không (phải là không)
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("Đăng ký thất bại - Địa chỉ Email đã tồn tại")
    void registerAccount_DuplicateEmail_ThrowsException() {
        // GIA GIẢ ĐỊNH (Stubbing): phone duy nhất (false), nhưng email trùng lặp (true)
        when(accountRepository.existsByPhone(request.getPhone())).thenReturn(false);
        when(accountRepository.existsByEmail(request.getEmail())).thenReturn(true);

        // THỰC HIỆN & KIỂM TRA LỖI NGOẠI LỆ
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            accountService.registerAccount(request);
        });

        assertEquals("Email này đã được sử dụng!", exception.getMessage());

        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("Đăng ký thất bại - Số CCCD đã tồn tại")
    void registerAccount_DuplicateCitizenId_ThrowsException() {
        // GIA GIẢ ĐỊNH (Stubbing): phone, email hợp lệ (false), nhưng CCCD trùng lặp (true)
        when(accountRepository.existsByPhone(request.getPhone())).thenReturn(false);
        when(accountRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(accountRepository.existsByCitizenId(request.getCitizenId())).thenReturn(true);

        // THỰC HIỆN & KIỂM TRA LỖI NGOẠI LỆ
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            accountService.registerAccount(request);
        });

        assertEquals("Khách hàng đã mở tài khoản bằng số căn cước công dân này!", exception.getMessage());

        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("Đăng ký thành công kèm Thử lại khi sinh trùng Số Tài Khoản")
    void registerAccount_AccountNumberCollision_RetrySuccess() {
        // GIA GIẢ ĐỊNH (Stubbing):
        when(accountRepository.existsByPhone(request.getPhone())).thenReturn(false);
        when(accountRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(accountRepository.existsByCitizenId(request.getCitizenId())).thenReturn(false);
        
        // Giả sử lần đầu sinh số tài khoản bị trùng (true), lần thứ hai thành công (false)
        when(accountRepository.existsByAccountNumber(anyString()))
                .thenReturn(true)  // Lần lặp 1: trùng lặp số tài khoản
                .thenReturn(false); // Lần lặp 2: không trùng, thoát loop do-while

        // THỰC HIỆN HÀNH ĐỘNG
        RegisterResponse response = accountService.registerAccount(request);

        // KIỂM TRA KẾT QUẢ
        assertNotNull(response);
        assertNotNull(response.getAccountId());
        assertNotNull(response.getAccountNumber());
        assertEquals("PENDING", response.getStatus());

        // verify hàm check số tài khoản được gọi 2 lần (lần 1 bị trùng, lần 2 hợp lệ)
        verify(accountRepository, times(2)).existsByAccountNumber(anyString());
        // verify hàm save được gọi đúng 1 lần
        verify(accountRepository, times(1)).save(any(Account.class));
    }
}
