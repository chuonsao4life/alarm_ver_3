# Test Videos Directory

Tạm thời, hãy đặt các video cần test vào thư mục này để ứng dụng phân tích khi báo thức kêu.

**Quy tắc:**
1. Tên file phải là: `test.mp4`
2. File phải ở định dạng `.mp4`
3. File nên quay toàn thân để MediaPipe có thể nhận diện được các điểm (hông, đầu gối, mắt cá chân).

Sau khi thêm file, build lại ứng dụng. Khi chuông báo thức kêu và chọn "Verify Video", ứng dụng sẽ tự động tải file `test.mp4` từ thư mục này lên để chạy thuật toán đếm High Knees.
