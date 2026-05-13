package com.ss14_01.service;

public class PaymentService {
//    public void cancelOrder(Long orderId) {
//
//        Session session = HibernateUtils
//                .getSessionFactory()
//                .openSession();
//
//        Transaction tx = null;
//
//        try {
//
//            // Khởi tạo transaction
//            tx = session.beginTransaction();
//
//            // Tìm đơn hàng
//            Order order = session.get(Order.class, orderId);
//
//            // Kiểm tra đơn hàng tồn tại
//            if (order == null) {
//                throw new Exception("Đơn hàng không tồn tại!");
//            }
//
//            // Bước 1: Hủy đơn hàng
//            order.setStatus("CANCELLED");
//            session.update(order);
//
//            // Kiểm tra productId
//            if (order.getProductId() == null) {
//                throw new Exception("Sản phẩm không hợp lệ!");
//            }
//
//            // Bước 2: Hoàn kho
//            Product product = session.get(
//                    Product.class,
//                    order.getProductId()
//            );
//
//            // Kiểm tra sản phẩm tồn tại
//            if (product == null) {
//                throw new Exception("Sản phẩm không tồn tại!");
//            }
//
//            // Hoàn lại số lượng
//            product.setStock(
//                    product.getStock() + order.getQuantity()
//            );
//
//            session.update(product);
//
//            // Xác nhận hoàn tất transaction
//            tx.commit();
//
//            System.out.println("Hủy đơn thành công!");
//
//        } catch (Exception e) {
//
//            // Rollback nếu có lỗi
//            if (tx != null) {
//                tx.rollback();
//            }
//
//            System.out.println("Lỗi: " + e.getMessage());
//
//        } finally {
//
//            session.close();
//        }
//    }
}
//Phần 1 - Phân tích
//Vì sao không có Transaction thì dữ liệu bị sai?
//
//Trong code hiện tại:
//
//        order.setStatus("CANCELLED");
//session.update(order);
//
//đơn hàng đã được cập nhật trạng thái thành:
//
//CANCELLED
//
//Sau đó mới tới bước:
//
//Product product = session.get(Product.class, order.getProductId());
//
//Nếu:
//
//        order.getProductId()
//
//trả về null
//
//hoặc product không tồn tại:
//
//product == null
//
//thì chương trình sẽ lỗi ở bước hoàn kho.
//
//Vấn đề nghiêm trọng
//
//Do không có Transaction:
//
//Hibernate/JDBC đang chạy kiểu auto-commit
//Mỗi lệnh update có thể được lưu ngay xuống DB
//Không có rollback để hoàn tác
//
//Kết quả:
//
//Dữ liệu	Trạng thái
//Order	CANCELLED
//Kho hàng	KHÔNG được hoàn
//Thiệt hại nghiệp vụ
//
//Hệ thống nghĩ rằng:
//
//        ✅ Đơn đã hủy
//❌ Nhưng kho không tăng lại số lượng
//
//Điều này gây:
//
//Sai tồn kho
//Thất thoát số lượng sản phẩm
//Báo cáo kho bị lệch
//Có thể dẫn tới:
//hết hàng giả
//bán thiếu sản phẩm
//sai doanh thu
//Transaction cần đảm bảo
//
//Hai thao tác:
//
//Hủy đơn
//Hoàn kho
//
//phải:
//
//Hoặc cùng thành công
//Hoặc cùng thất bại
//
//Đó chính là tính:
//
//Atomicity
//
//của ACID.
