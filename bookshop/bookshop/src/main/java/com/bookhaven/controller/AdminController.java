
package com.bookhaven.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import java.security.Principal;
import java.util.List;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.TreeMap;
import java.time.Duration;
import java.util.HashMap;

import com.bookhaven.repository.BookRepository;
import com.bookhaven.repository.OrderRepository;
import com.bookhaven.repository.UserRepository;
import com.bookhaven.model.Book;
import com.bookhaven.model.Category;
import com.bookhaven.model.Complaint;
import com.bookhaven.model.Order;
import com.bookhaven.service.BookService;
import com.bookhaven.service.CategoryService;
import com.bookhaven.repository.OrderItemRepository;
import com.bookhaven.service.UserService;
import com.bookhaven.repository.PaymentRepository;
import com.bookhaven.service.PaymentService;
import com.bookhaven.model.Payment;
import com.bookhaven.service.AuditLogService;
import com.bookhaven.model.Users;
import com.bookhaven.repository.CategoryRepository;
import com.bookhaven.repository.ComplaintRepository;
import com.bookhaven.service.ContactMessageService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final BookService bookService;
    private final CategoryService categoryService;
    private final BookRepository bookRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserService userService;
    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;
    private final AuditLogService auditLogService;
    private final CategoryRepository categoryRepository;
    private final ComplaintRepository complaintRepository;
    private final ContactMessageService contactMessageService;

    public AdminController(BookService bookService,
            CategoryService categoryService,
            BookRepository bookRepository,
            OrderRepository orderRepository,
            UserRepository userRepository,
            OrderItemRepository orderItemRepository,
            UserService userService,
            PaymentRepository paymentRepository,
            CategoryRepository categoryRepository,
            ComplaintRepository complaintRepository,
            PaymentService paymentService,
            AuditLogService auditLogService,
            ContactMessageService contactMessageService) {

        this.bookService = bookService;
        this.categoryService = categoryService;
        this.bookRepository = bookRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.orderItemRepository = orderItemRepository;
        this.userService = userService;
        this.paymentRepository = paymentRepository;
        this.paymentService = paymentService;
        this.auditLogService = auditLogService;
        this.categoryRepository = categoryRepository;
        this.complaintRepository = complaintRepository;
        this.contactMessageService = contactMessageService;
    }


 // Admin Dashboard
    @GetMapping
    public String adminDashboard(Model model) {

        // Dashboard card counts
        model.addAttribute("totalBooks", bookRepository.count());
        model.addAttribute("totalOrders", orderRepository.count());
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalCategories", categoryRepository.count());
        model.addAttribute("totalPayments", paymentRepository.count());
        model.addAttribute("totalComplaints", complaintRepository.count());
        model.addAttribute("totalContactMessages",
                contactMessageService.getAllMessages().size());

        // Get all refunded payments
        List<Payment> refundedPayments =
                paymentRepository.findByPaymentStatusOrderByRefundDateDesc("REFUNDED");

        // Total number of refunds
        model.addAttribute("totalRefundCount", refundedPayments.size());

        // Calculate total refunded amount
        BigDecimal totalRefundedAmount = refundedPayments.stream()
                .map(Payment::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("totalRefundedAmount", totalRefundedAmount);

        // Find latest refund date
        LocalDateTime latestRefundDate = refundedPayments.stream()
                .map(Payment::getRefundDate)
                .filter(date -> date != null)
                .max(LocalDateTime::compareTo)
                .orElse(null);

        model.addAttribute("latestRefundDate", latestRefundDate);

        // Monthly refund summary
        Map<String, BigDecimal> monthlyRefundSummary = new TreeMap<>();

        for (Payment payment : refundedPayments) {

            if (payment.getRefundDate() != null && payment.getAmount() != null) {

                String month = YearMonth.from(payment.getRefundDate()).toString();

                monthlyRefundSummary.merge(
                        month,
                        payment.getAmount(),
                        BigDecimal::add
                );
            }
        }

        model.addAttribute("monthlyRefundSummary", monthlyRefundSummary);
        
     // Unread notifications
        long unreadComplaints = complaintRepository.countByStatus("OPEN");

        long unreadContactMessages =
                contactMessageService.getAllMessages().stream()
                        .filter(message -> "NEW".equals(message.getStatus()))
                        .count();

        model.addAttribute("unreadComplaints", unreadComplaints);

        model.addAttribute("unreadContactMessages", unreadContactMessages);

        model.addAttribute("totalNotifications",
                unreadComplaints + unreadContactMessages);

        return "admin/dashboard";
    }

//Manage and Search Books
@GetMapping("/books")
public String manageBooks(
      @RequestParam(required = false) String keyword,
      Model model) {

	List<Book> books = bookService.getActiveBooks();

  // Search books
  if (keyword != null && !keyword.trim().isEmpty()) {

      String search = keyword.trim().toLowerCase();

      books = books.stream()
              .filter(book ->
                      (book.getTitle() != null &&
                       book.getTitle().toLowerCase().contains(search))

                      ||

                      (book.getAuthor() != null &&
                       book.getAuthor().toLowerCase().contains(search))

                      ||

                      (book.getCategory() != null &&
                       book.getCategory().getName() != null &&
                       book.getCategory().getName().toLowerCase().contains(search))
              )
              .toList();
  }

  model.addAttribute("books", books);
  model.addAttribute("keyword", keyword);

  return "admin/books";
}

//Display deleted (inactive) books
@GetMapping("/books/deleted")
public String viewDeletedBooks(Model model) {

 List<Book> deletedBooks = bookRepository.findByActiveFalse();

 model.addAttribute("books", deletedBooks);

 return "admin/deleted-books";
}

//Restore a deleted book
@PostMapping("/books/restore/{id}")
public String restoreBook(
     @PathVariable Long id,
     RedirectAttributes redirectAttributes) {

 bookService.restoreBook(id);

 redirectAttributes.addFlashAttribute(
         "successMessage",
         "Book restored successfully!");

 return "redirect:/admin/books/deleted";
}
    
    // Display Add Book Form
    @GetMapping("/books/add")
    public String showAddBookForm(Model model) {

        model.addAttribute("book", new Book());
        model.addAttribute("categories",
                categoryService.getActiveCategories());

        return "admin/add-book";
    }

    // Save a new book
    @PostMapping("/books/add")
    public String addBook(
            @ModelAttribute("book") Book book,
            @RequestParam("category") Long categoryId) {

        Category category = categoryService.getCategoryById(categoryId)
                .orElseThrow(() ->
                    new RuntimeException("Category not found!"));

        book.setCategory(category);

        bookService.addBook(book);

        return "redirect:/admin/books";
    }
    
    // Display Edit Book Form
    @GetMapping("/books/edit/{id}")
    public String showEditBookForm(
            @PathVariable Long id,
            Model model) {

        Book book = bookService.getBookById(id)
                .orElseThrow(() ->
                    new RuntimeException("Book not found!"));

        model.addAttribute("book", book);
        model.addAttribute("categories",
                categoryService.getActiveCategories());

        return "admin/edit-book";
    }

    // Update an existing book
    @PostMapping("/books/edit/{id}")
    public String updateBook(
            @PathVariable Long id,
            @ModelAttribute("book") Book updatedBook,
            @RequestParam("category") Long categoryId) {

        Category category = categoryService.getCategoryById(categoryId)
                .orElseThrow(() ->
                    new RuntimeException("Category not found!"));

        updatedBook.setCategory(category);

        bookService.updateBook(id, updatedBook);

        return "redirect:/admin/books";
    }

    // Delete a book
    @PostMapping("/books/delete/{id}")
    public String deleteBook(@PathVariable Long id) {

        bookService.deleteBook(id);

        return "redirect:/admin/books";
    }

 // Display and search/filter payments
    @GetMapping("/payments")
    public String managePayments(
            @RequestParam(required = false) String transactionId,
            @RequestParam(required = false) String paymentMethod,
            @RequestParam(required = false) String paymentStatus,
            Model model) {

        List<Payment> payments = paymentRepository.findAll();

        // Search by transaction ID
        if (transactionId != null && !transactionId.trim().isEmpty()) {
            payments = payments.stream()
                    .filter(payment -> payment.getTransactionId() != null &&
                            payment.getTransactionId().toLowerCase()
                                    .contains(transactionId.trim().toLowerCase()))
                    .toList();
        }

        // Filter by payment method
        if (paymentMethod != null && !paymentMethod.isEmpty()) {
            payments = payments.stream()
                    .filter(payment -> payment.getPaymentMethod().equals(paymentMethod))
                    .toList();
        }

        // Filter by payment status
        if (paymentStatus != null && !paymentStatus.isEmpty()) {
            payments = payments.stream()
                    .filter(payment -> payment.getPaymentStatus().equals(paymentStatus))
                    .toList();
        }

        model.addAttribute("payments", payments);
        model.addAttribute("transactionId", transactionId);
        model.addAttribute("selectedMethod", paymentMethod);
        model.addAttribute("selectedStatus", paymentStatus);

        return "admin/payments";
    }
    

 // Process a payment refund
 @PostMapping("/payments/{paymentId}/refund")
 public String refundPayment(
         @PathVariable Long paymentId,
         RedirectAttributes redirectAttributes) {

     try {
         paymentService.refundPayment(paymentId);

         redirectAttributes.addFlashAttribute(
                 "successMessage",
                 "Payment refunded successfully!");

     } catch (RuntimeException e) {

         redirectAttributes.addFlashAttribute(
                 "errorMessage",
                 e.getMessage());
     }

     return "redirect:/admin/payments";
 }


 // Display, search and filter Refund History
    @GetMapping("/refund-history")
    public String viewRefundHistory(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) String paymentMethod,
            Model model) {

        List<Payment> refundedPayments =
                paymentRepository.findByPaymentStatusOrderByRefundDateDesc("REFUNDED");

        // Search by transaction ID, customer name, email, or order ID
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            String keyword = searchTerm.trim().toLowerCase();

            refundedPayments = refundedPayments.stream()
                    .filter(payment -> {
                        boolean transactionMatch =
                                payment.getTransactionId() != null &&
                                payment.getTransactionId().toLowerCase().contains(keyword);

                        boolean customerNameMatch =
                                payment.getOrder() != null &&
                                payment.getOrder().getUser() != null &&
                                payment.getOrder().getUser().getName() != null &&
                                payment.getOrder().getUser().getName().toLowerCase().contains(keyword);

                        boolean emailMatch =
                                payment.getOrder() != null &&
                                payment.getOrder().getUser() != null &&
                                payment.getOrder().getUser().getEmail() != null &&
                                payment.getOrder().getUser().getEmail().toLowerCase().contains(keyword);

                        boolean orderIdMatch =
                                payment.getOrder() != null &&
                                String.valueOf(payment.getOrder().getId()).contains(keyword);

                        return transactionMatch || customerNameMatch ||
                               emailMatch || orderIdMatch;
                    })
                    .toList();
        }

        // Filter by payment method
        if (paymentMethod != null && !paymentMethod.isEmpty()) {
            refundedPayments = refundedPayments.stream()
                    .filter(payment -> payment.getPaymentMethod() != null &&
                            payment.getPaymentMethod().equals(paymentMethod))
                    .toList();
        }

        model.addAttribute("refundedPayments", refundedPayments);
        model.addAttribute("searchTerm", searchTerm);
        model.addAttribute("selectedMethod", paymentMethod);

        return "admin/refund-history";
    }

 // Display all customer orders
    @GetMapping("/orders")
    public String manageOrders(
            @RequestParam(value = "keyword", required = false) String keyword,
            Model model) {

        List<Order> orders = orderRepository.findAll(
                Sort.by(Sort.Direction.DESC, "orderDate")
        );

        if (keyword != null && !keyword.trim().isEmpty()) {

            String search = keyword.trim().toLowerCase();

            orders = orders.stream()
                    .filter(order ->
                            String.valueOf(order.getId()).contains(search)
                            || (order.getUser().getName() != null
                                && order.getUser().getName().toLowerCase().contains(search))
                            || (order.getUser().getEmail() != null
                                && order.getUser().getEmail().toLowerCase().contains(search))
                    )
                    .collect(java.util.stream.Collectors.toList());
        }

        model.addAttribute("orders", orders);
        model.addAttribute("keyword", keyword);

        return "admin/orders";
    }
    
    @GetMapping("/orders/{id}")
    public String viewOrderDetails(@PathVariable Long id, Model model) {

        Order order = orderRepository.findById(id).orElse(null);

        if (order == null) {
            return "redirect:/admin/orders";
        }

        model.addAttribute("order", order);

        model.addAttribute("orderItems",
                orderItemRepository.findByOrder_Id(id));

        // Retrieve payment information for this order
        model.addAttribute("payment",
                paymentRepository.findByOrder_Id(id).orElse(null));

        return "admin/order-details";
    }
    
 // Update customer order status
    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(
            @PathVariable Long id,
            @RequestParam("status") String status) {

    	if (!status.equals("PENDING") &&
    		    !status.equals("CONFIRMED") &&
    		    !status.equals("PROCESSING") &&
    		    !status.equals("SHIPPED") &&
    		    !status.equals("DELIVERED") &&
    		    !status.equals("CANCELLED")) {

            return "redirect:/admin/orders/" + id;
        }

        Order order = orderRepository.findById(id).orElse(null);

        if (order == null) {
            return "redirect:/admin/orders";
        }

        order.setStatus(status);
        orderRepository.save(order);

        return "redirect:/admin/orders/" + id;
    }
    
 // Confirm Cash on Delivery payment
    @PostMapping("/orders/{id}/confirm-payment")
    public String confirmCashOnDeliveryPayment(@PathVariable Long id) {

        try {
            paymentService.confirmCashOnDeliveryPayment(id);
        } catch (RuntimeException e) {
            return "redirect:/admin/orders/" + id;
        }

        return "redirect:/admin/orders/" + id;
    }
    
 // Display all categories
    @GetMapping("/categories")
    public String manageCategories(
            @RequestParam(value = "keyword", required = false) String keyword,
            Model model) {

        if (keyword != null && !keyword.trim().isEmpty()) {

            model.addAttribute("categories",
                    categoryService.searchCategories(keyword.trim()));

        } else {

        	model.addAttribute("categories",
        	        categoryService.getActiveCategories());
        }

        model.addAttribute("keyword", keyword);

        return "admin/categories";
    }
    
 // Display deleted categories
    @GetMapping("/categories/deleted")
    public String viewDeletedCategories(Model model) {

        model.addAttribute(
                "categories",
                categoryService.getDeletedCategories());

        return "admin/deleted-categories";
    }
    
 // Restore a deleted category
    @PostMapping("/categories/restore/{id}")
    public String restoreCategory(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        categoryService.restoreCategory(id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Category restored successfully!");

        return "redirect:/admin/categories/deleted";
    }

    // Display Add Category Form
    @GetMapping("/categories/add")
    public String showAddCategoryForm(Model model) {

        model.addAttribute("category", new Category());

        return "admin/add-category";
    }

    // Save a new category
    @PostMapping("/categories/add")
    public String addCategory(
            @ModelAttribute("category") Category category) {

        categoryService.addCategory(category);

        return "redirect:/admin/categories";
    }

    // Display Edit Category Form
    @GetMapping("/categories/edit/{id}")
    public String showEditCategoryForm(
            @PathVariable Long id, Model model) {

        Category category = categoryService.getCategoryById(id)
                .orElseThrow(() ->
                    new RuntimeException("Category not found!"));

        model.addAttribute("category", category);

        return "admin/edit-category";
    }

    // Update an existing category
    @PostMapping("/categories/edit/{id}")
    public String updateCategory(
            @PathVariable Long id,
            @ModelAttribute("category") Category updatedCategory) {

        categoryService.updateCategory(id, updatedCategory);

        return "redirect:/admin/categories";
    }

    // Delete a category
    @PostMapping("/categories/delete/{id}")
    public String deleteCategory(
            @PathVariable Long id,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

        try {
            categoryService.deleteCategory(id);

            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Category deleted successfully!");

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage());
        }

        return "redirect:/admin/categories";
    }
    

@GetMapping("/users")
public String manageUsers(
        @RequestParam(value = "keyword", required = false) String keyword,
        Model model) {

    List<Users> users = userService.searchUsers(keyword);

    Map<Long, String> remainingAccessTime = new HashMap<>();

    for (Users user : users) {

        if (user.isSuspended() && user.getSuspendedAt() != null) {

            LocalDateTime expiryDate = user.getSuspendedAt().plusDays(2);

            Duration remaining = Duration.between(
                    LocalDateTime.now(), expiryDate);

            if (remaining.isNegative() || remaining.isZero()) {
                remainingAccessTime.put(user.getId(), "Expired");
            } else {

                long days = remaining.toDays();
                long hours = remaining.toHours() % 24;
                long minutes = remaining.toMinutes() % 60;

                remainingAccessTime.put(
                        user.getId(),
                        days + " days, " + hours + " hours, "
                                + minutes + " minutes"
                );
            }
        }
    }

    model.addAttribute("users", users);
    model.addAttribute("keyword", keyword);
    model.addAttribute("remainingAccessTime", remainingAccessTime);

    return "admin/users";
}

    
 // Display individual user details
    @GetMapping("/users/{id}")
    public String viewUserDetails(
            @PathVariable Long id,
            Model model) {

        var user = userRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("User not found!"));

        model.addAttribute("user", user);

        return "admin/user-details";
    }
    
 // Delete a customer account
    @PostMapping("/users/delete/{id}")
    public String deleteCustomer(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            userService.deleteCustomer(id, principal.getName());

            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Customer account deleted successfully!");

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage());
        }

        return "redirect:/admin/users";
    }
    

    // Suspend a customer account
    @PostMapping("/users/suspend/{id}")
    public String suspendCustomer(
            @PathVariable Long id,
            @RequestParam("reason") String reason,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            userService.suspendCustomer(
                id,
                reason,
                principal.getName()
            );

            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Customer account suspended successfully! " +
                "The customer has 2 days of restricted access."
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage()
            );
        }

        return "redirect:/admin/users";
    }

    // Unsuspend a customer account
    @PostMapping("/users/unsuspend/{id}")
    public String unsuspendCustomer(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            userService.unsuspendCustomer(
                id,
                principal.getName()
            );

            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Customer account restored successfully!"
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage()
            );
        }

        return "redirect:/admin/users";
    }
 // Display, search and filter customer contact messages
    @GetMapping("/contact-messages")
    public String manageContactMessages(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            Model model) {

        List<com.bookhaven.model.ContactMessage> messages;

        // Search messages by customer name or email
        if (keyword != null && !keyword.trim().isEmpty()) {
            messages = contactMessageService.searchMessages(keyword.trim());
        } else if (status != null && !status.isEmpty()) {
            messages = contactMessageService.getMessagesByStatus(status);
        } else {
            messages = contactMessageService.getAllMessages();
        }

        // Apply status filter together with keyword search
        if (keyword != null && !keyword.trim().isEmpty()
                && status != null && !status.isEmpty()) {
            messages = messages.stream()
                    .filter(message -> status.equals(message.getStatus()))
                    .toList();
        }

        model.addAttribute("messages", messages);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedStatus", status);

        return "admin/contact-messages";
    }

    // Display individual contact message
    @GetMapping("/contact-messages/{id}")
    public String viewContactMessage(
            @PathVariable Long id,
            Model model) {

        var message = contactMessageService.getMessageById(id);

        model.addAttribute("contactMessage", message);

        return "admin/contact-message-details";
    }

    // Update contact message status
    @PostMapping("/contact-messages/{id}/status")
    public String updateContactMessageStatus(
            @PathVariable Long id,
            @RequestParam("status") String status,
            RedirectAttributes redirectAttributes) {

        if (!status.equals("NEW")
                && !status.equals("READ")
                && !status.equals("REPLIED")) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Invalid message status!");

            return "redirect:/admin/contact-messages/" + id;
        }

        var message = contactMessageService.getMessageById(id);
        message.setStatus(status);

        // Save the updated status
        contactMessageService.saveMessageStatus(message);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Message status updated successfully!");

        return "redirect:/admin/contact-messages/" + id;
    }
    
    // Display admin notifications for new complaints and contact messages
    @GetMapping("/notifications")
    public String viewNotifications(Model model) {

        // Get all new complaints
        List<Complaint> newComplaints =
                complaintRepository.findByStatusIgnoreCaseOrderByCreatedAtDesc("OPEN");

        // Get all new contact messages
        var newContactMessages =
                contactMessageService.getMessagesByStatus("NEW");

        model.addAttribute("newComplaints", newComplaints);

        model.addAttribute("newContactMessages", newContactMessages);

        model.addAttribute("totalNotifications",
                newComplaints.size() + newContactMessages.size());

        return "admin/notifications";
    }

}
