package com.demo.servlet;


import com.demo.model.User;
import com.demo.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


import java.io.IOException;
import java.util.List;


@WebServlet(urlPatterns = "/api/users/*")
public class AdvancedServlet extends HttpServlet {
    private UserService userService;
    private ObjectMapper mapper;


    @Override
    public void init() throws ServletException {
// in a real app this would come from DI / context
        this.userService = new UserService();
        this.mapper = new ObjectMapper();
    }


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
// /api/users or /api/users/{id}
        String pathInfo = req.getPathInfo(); // may be null or "/{id}"
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");


        if (pathInfo == null || pathInfo.equals("/")) {
            List<User> all = userService.listAll();
            mapper.writeValue(resp.getWriter(), all);
            return;
        }


        String idStr = pathInfo.substring(1);
        try {
            int id = Integer.parseInt(idStr);
            User u = userService.find(id);
            if (u == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                mapper.writeValue(resp.getWriter(), java.util.Map.of("error", "User not found"));
            } else {
                mapper.writeValue(resp.getWriter(), u);
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(resp.getWriter(), java.util.Map.of("error", "Invalid id"));
        }
    }

@Override
protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
// create user from JSON body
    resp.setContentType("application/json");
    resp.setCharacterEncoding("UTF-8");
    User u = mapper.readValue(req.getInputStream(), User.class);
    User created = userService.create(u);
    resp.setStatus(HttpServletResponse.SC_CREATED);
    mapper.writeValue(resp.getWriter(), created);
}


@Override
protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    String pathInfo = req.getPathInfo();
    resp.setContentType("application/json");
    resp.setCharacterEncoding("UTF-8");
    if (pathInfo == null || pathInfo.equals("/")) {
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        mapper.writeValue(resp.getWriter(), java.util.Map.of("error", "Missing id"));
        return;
    }
    String idStr = pathInfo.substring(1);
    try {
        int id = Integer.parseInt(idStr);
        User u = mapper.readValue(req.getInputStream(), User.class);
        User updated = userService.update(id, u);
        if (updated == null) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            mapper.writeValue(resp.getWriter(), java.util.Map.of("error", "User not found"));
        } else {
            mapper.writeValue(resp.getWriter(), updated);
        }
    } catch (NumberFormatException e) {
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        mapper.writeValue(resp.getWriter(), java.util.Map.of("error", "Invalid id"));
    }
}


@Override
protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    String pathInfo = req.getPathInfo();
    resp.setContentType("application/json");
    resp.setCharacterEncoding("UTF-8");
    if (pathInfo == null || pathInfo.equals("/")) {
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        mapper.writeValue(resp.getWriter(), java.util.Map.of("error", "Missing id"));
        return;
    }
    String idStr = pathInfo.substring(1);
    try {
        int id = Integer.parseInt(idStr);
        boolean ok = userService.delete(id);
        if (!ok) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            mapper.writeValue(resp.getWriter(), java.util.Map.of("error", "User not found"));
        } else {
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        }
    } catch (NumberFormatException e) {
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        mapper.writeValue(resp.getWriter(), java.util.Map.of("error", "Invalid id"));
    }
}
}