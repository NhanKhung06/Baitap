package servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

// Giả sử bạn có User và userDAO (bạn cần tạo 2 class này)
import model.User;
import dao.UserDAO;

@WebServlet(name = "UseServlet", urlPatterns = {"/UseServlet"})
public class UseServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO(); // Gọi DAO xử lý CSDL

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        String action = request.getParameter("action");
        if (action == null) {
            action = "form";
        }

        switch (action) {
            case "form":
                System.out.println("Hiển thị form thêm user");
                showForm(response);
                break;
            case "insert":
                System.out.println("Xử lý thêm user");
                insertUser(request, response);
                break;
            case "list":
                System.out.println("Hiển thị danh sách user");
                listUsers(request, response);
                break;
            case "edit":
                System.out.println("Hiển thị form sửa user");
                showEditForm(request, response);
                break;
            case "update":
                System.out.println("Xử lý cập nhật user");
                updateUser(request, response);
                break;
            case "delete":
                System.out.println("Xoá user");
                deleteUser(request, response); 
                break;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "User Management Servlet";
    }

    // =============== Các method xử lý ===============

    private void listUsers(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            List<User> list = userDAO.selectAllUsers();

            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Danh sách User</title>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("</head><body>");
            out.println("<h2>Add New User</h2>");
            out.println("<a href='UseServlet?action=form'>Add New User</a><br><br>");

            out.println("<table border='1' cellspacing='0' cellpadding='5'>");
            out.println("<tr><th>ID</th><th>Name</th><th>Email</th><th>Country</th><th>Action</th></tr>");

            for (User u : list) {
                out.println("<tr>"
                        + "<td>" + u.getId() + "</td>"
                        + "<td>" + u.getName() + "</td>"
                        + "<td>" + u.getEmail() + "</td>"
                        + "<td>" + u.getCountry() + "</td>"
                        + "<td>"
                        + "<a href='UseServlet?action=edit&id=" + u.getId() + "'>Edit</a> | "
                        + "<a href='UseServlet?action=delete&id=" + u.getId() + "'>Delete</a>"
                        + "</td></tr>");
            }

            out.println("</table>");
            out.println("</body></html>");
        }
    }

    private void showForm(HttpServletResponse response) {
    response.setContentType("text/html;charset=UTF-8");
    try (PrintWriter out = response.getWriter()) {
        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Add User</title>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("</head><body>");
        out.println("<h2>Add New User</h2>");

        out.println("<form method='POST' action='UseServlet'>");
        out.println("<input type='hidden' name='action' value='insert'/>");

        out.println("<label>Name</label><br>");
        out.println("<input type='text' name='name'/><br><br>");

        out.println("<label>Password</label><br>");
        out.println("<input type='password' name='password'/><br><br>");

        out.println("<label>Email</label><br>");
        out.println("<input type='email' name='email'/><br><br>");

        out.println("<label>Country</label><br>");
        out.println("<select name='country'>");
        out.println("<option value='VietNam'>Vietnam</option>");
        out.println("<option value='US'>US</option>");
        out.println("<option value='Lao'>Laos</option>");
        out.println("<option value='Singapore'>Singapore</option>");
        out.println("</select><br><br>");

        out.println("<input type='submit' value='Save'/>");
        out.println("</form>");

        out.println("<br><a href='UseServlet?action=list'>View Users</a>");
        out.println("</body></html>");
    } catch (IOException ex) {
        System.out.println("Error: " + ex.getMessage());
    }
}


    private void insertUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String name = request.getParameter("name");
        String password = request.getParameter("password");
        String email = request.getParameter("email");
        String country = request.getParameter("country");

        User newUser = new User(name, password, email, country);
        userDAO.insertUser(newUser);

        response.sendRedirect("UseServlet?action=list");
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        User u = userDAO.selectUser(id);

        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Edit User</title>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("</head><body>");
            out.println("<h2>Edit User</h2>");

            out.println("<form method='POST' action='UseServlet'>");
            out.println("<input type='hidden' name='action' value='update'/>");
            out.println("<input type='hidden' name='id' value='" + u.getId() + "'/>");

            out.println("<label>Name</label><br>");
            out.println("<input type='text' name='name' value='" + u.getName() + "'/><br><br>");

            out.println("<label>Password</label><br>");
            out.println("<input type='password' name='password' value='" + u.getPassword() + "'/><br><br>");

            out.println("<label>Email</label><br>");
            out.println("<input type='email' name='email' value='" + u.getEmail() + "'/><br><br>");

            out.println("<label>Country</label><br>");
            out.println("<select name='country'>");
            String[] countries = {"VietNam", "US", "Lao", "Singapore"};
            for (String c : countries) {
                if (c.equals(u.getCountry())) {
                    out.println("<option value='" + c + "' selected>" + c + "</option>");
                } else {
                    out.println("<option value='" + c + "'>" + c + "</option>");
                }
            }
            out.println("</select><br><br>");

            out.println("<input type='submit' value='Update'/>");
            out.println("</form>");

            out.println("<br><a href='UseServlet?action=list'>View Users</a>");
            out.println("</body></html>");
        }
    }

    private void updateUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        String name = request.getParameter("name");
        String password = request.getParameter("password");
        String email = request.getParameter("email");
        String country = request.getParameter("country");

        User u = new User(id, name, password, email, country);
        userDAO.updateUser(u);

        response.sendRedirect("UseServlet?action=list");
    }

    private void deleteUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        userDAO.deleteUser(id);
        response.sendRedirect("UseServlet?action=list");
    }
}
