package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import com.vbs.demo.dto.ForgotPasswordDto;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class UserController
{
    @Autowired
    UserRepo userRepo;
    @Autowired
    HistoryRepo historyRepo;
    @Autowired
    TransactionRepo transactionRepo;

    @PostMapping("/register")
    public String register(@RequestBody User user)
    {
        userRepo.save(user);
        return "Registered Successfully";

    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDto u)
    {
        User user = userRepo.findByUsername(u.getUsername());
        if (user == null) {
            return "User not found";

        }
        if (!u.getPassword().equals(user.getPassword())) {
            return "Password Incorrect";
        }
        if (!u.getRole().equals(user.getRole())) {
            return "Role Incorrect";
        }
        return String.valueOf(user.getId());

    }

    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;

    }

    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj) {
        User user = userRepo.findById(obj.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (obj.getKey().equalsIgnoreCase("name")) {
            if (user.getName().equals("obj.getValue"))
                return "Name cannot be updated ";
            user.setName(obj.getValue());
        } else if (obj.getKey().equals("password")) {
            if (user.getPassword().equalsIgnoreCase(obj.getValue()))
                return "password cannot be updated";
            user.setPassword(obj.getValue());
        } else if (obj.getKey().equalsIgnoreCase("email")) {
            User user2 = userRepo.findByEmail(obj.getValue());
            if (user2 != null)
                return "Email already exists";
            user.setEmail(obj.getValue());
        } else {
            return "Invalid Key";
        }
        userRepo.save(user);

        return " Update completed successfully ";

    }

    @PostMapping("/add/{adminId}")
    public String addUser(@RequestBody User user, @PathVariable int adminId) {
        History h1 = new History();
        h1.setDescription("Admin " + adminId + "created User " + user.getUsername());
        userRepo.save(user);
        historyRepo.save(h1);
        Transactions t = new Transactions();
        t.setAmount(user.getBalance());
        t.setCurrBalance(user.getBalance());
        t.setDescription("Rs" + user.getBalance() + "Deposited Successfully");
        t.setUserId(user.getId());
        transactionRepo.save(t);
        return "User added successfully";
    }

    @GetMapping("/users")
    public List<User> getAllUsers(@RequestParam String sortBy, @RequestParam String order) {
        Sort sort;
        if (order.equalsIgnoreCase("desc")) {
            sort = Sort.by(sortBy).descending();
        } else {
            sort = Sort.by(sortBy).ascending();
        }
        return userRepo.findAllByRole("customer", sort);
    }

    @GetMapping("/users/{keyword}")
    public List<User> search(@PathVariable String keyword) {
        return userRepo.findAllByUsernameContainingIgnoreCaseAndRole(keyword, "customer");
    }

    @DeleteMapping("delete-user/{userId}/admin/{adminId}")
    public String deleteUser(@PathVariable int userId, @PathVariable int adminId)
    {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("user not found"));
        if (user.getBalance() > 0)
        {
            return "please empty account to delete";
        }
        History h2 = new History();
        h2.setDescription("Admin "+adminId+ "deleted User "  + user.getUsername());
        historyRepo.save(h2);
        userRepo.delete(user);
        return "User deleted successfully";


    }
    @GetMapping("/histories")
    public List<History> givenHistory()
    {
        return historyRepo.findAll();
    }

    @GetMapping("/security-question/{username}")
    public String getSecurityQuestion(@PathVariable String username) {

        User user = userRepo.findByUsername(username);

        if (user == null) {
            return "User not found";
        }

        if (user.getSecurityQuestion() == null) {
            return "Security question not available";
        }

        return user.getSecurityQuestion();
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestBody ForgotPasswordDto obj) {

        User user = userRepo.findByUsername(obj.getUsername());

        if (user == null) {
            return "User not found";
        }

        if (obj.getSecurityAnswer() == null ||
                user.getSecurityAnswer() == null ||
                !user.getSecurityAnswer().trim()
                        .equalsIgnoreCase(obj.getSecurityAnswer().trim())) {

            return "Incorrect security answer";
        }

        if (obj.getNewPassword() == null ||
                obj.getNewPassword().trim().isEmpty()) {

            return "Password cannot be empty";
        }

        user.setPassword(obj.getNewPassword());
        userRepo.save(user);

        return "Password reset successfully";
    }

}
