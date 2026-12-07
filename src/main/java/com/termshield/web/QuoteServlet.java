package com.termshield.web;

import com.termshield.dao.XmlQuoteDao;
import com.termshield.dao.XmlRateDao;
import com.termshield.model.Quote;
import com.termshield.model.Rate;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class QuoteServlet extends HttpServlet {
    private XmlRateDao rates;
    private XmlQuoteDao quotes;

    @Override public void init() throws ServletException {
        try {
            rates = new XmlRateDao(getServletContext());
            quotes = new XmlQuoteDao(getServletContext());
        } catch (Exception e) {
            throw new ServletException("Unable to initialize quote data stores", e);
        }
    }

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String user = currentUser(request);
        if (user == null) {
            redirect(response, request, "/login");
            return;
        }
        String id = request.getParameter("id");
        if (id == null || !id.matches("Q\\d+")) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            Optional<Quote> found = quotes.findById(id);
            if (!found.isPresent() || !user.equals(found.get().getUsername())) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if ("delete".equals(request.getParameter("action"))) {
                quotes.delete(id);
                redirect(response, request, "/my-quotes");
                return;
            }
            request.setAttribute("quote", found.get());
            String view = "edit".equals(request.getParameter("action")) ? "/WEB-INF/views/edit-quote.jsp" : "/WEB-INF/views/result.jsp";
            request.getRequestDispatcher(view).forward(request, response);
        } catch (Exception e) {
            throw new ServletException("Unable to load quote", e);
        }
    }

    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("calculate".equals(action)) {
            calculate(request, response);
        } else if ("save".equals(action) || "update".equals(action)) {
            persist(request, response, action);
        } else if ("delete".equals(action)) {
            delete(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void calculate(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Map<String, String> errors = new LinkedHashMap<>();
        Quote quote = parseAndValidate(request, errors);
        if (!errors.isEmpty()) {
            returnToCalculator(request, response, errors);
            return;
        }
        try {
            applyRate(quote);
            quote.setUsername(currentUser(request));
            request.setAttribute("quote", quote);
            request.getRequestDispatcher("/WEB-INF/views/result.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException("Unable to calculate the quote", e);
        }
    }

    private void persist(HttpServletRequest request, HttpServletResponse response, String action) throws ServletException, IOException {
        String user = currentUser(request);
        if (user == null) {
            redirect(response, request, "/login");
            return;
        }
        Map<String, String> errors = new LinkedHashMap<>();
        Quote quote = parseAndValidate(request, errors);
        String id = request.getParameter("id");
        if ("update".equals(action) && (id == null || !id.matches("Q\\d+"))) errors.put("id", "A valid quote ID is required.");
        if (!errors.isEmpty()) {
            returnToCalculator(request, response, errors);
            return;
        }
        try {
            quote.setUsername(user);
            applyRate(quote);
            if ("save".equals(action)) {
                quotes.create(quote);
            } else {
                Optional<Quote> existing = quotes.findById(id);
                if (!existing.isPresent() || !user.equals(existing.get().getUsername())) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                quote.setId(id);
                quote.setCreatedDate(existing.get().getCreatedDate());
                quotes.update(quote);
            }
            redirect(response, request, "/my-quotes");
        } catch (Exception e) {
            throw new ServletException("Unable to save quote", e);
        }
    }

    private void delete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String user = currentUser(request);
        String id = request.getParameter("id");
        if (user == null) { redirect(response, request, "/login"); return; }
        if (id == null || !id.matches("Q\\d+")) { response.sendError(HttpServletResponse.SC_BAD_REQUEST); return; }
        try {
            Optional<Quote> existing = quotes.findById(id);
            if (!existing.isPresent() || !user.equals(existing.get().getUsername())) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            quotes.delete(id);
            redirect(response, request, "/my-quotes");
        } catch (Exception e) {
            throw new ServletException("Unable to delete quote", e);
        }
    }

    private Quote parseAndValidate(HttpServletRequest request, Map<String, String> errors) {
        Quote quote = new Quote();
        String age = clean(request.getParameter("age"));
        String coverage = clean(request.getParameter("coverageAmount"));
        String term = clean(request.getParameter("termYears"));
        String gender = clean(request.getParameter("gender"));
        String tobacco = clean(request.getParameter("tobaccoUse"));
        try {
            quote.setAge(Integer.parseInt(age));
            if (quote.getAge() < 18 || quote.getAge() > 65) errors.put("age", "Age must be from 18 through 65.");
        } catch (NumberFormatException e) { errors.put("age", "Enter a whole-number age from 18 through 65."); }
        try {
            quote.setCoverageAmount(Double.parseDouble(coverage));
            if (!Double.isFinite(quote.getCoverageAmount()) || quote.getCoverageAmount() < 100000 || quote.getCoverageAmount() > 2000000) {
                errors.put("coverageAmount", "Coverage must be between $100,000 and $2,000,000.");
            }
        } catch (NumberFormatException e) { errors.put("coverageAmount", "Enter a valid coverage amount."); }
        try {
            quote.setTermYears(Integer.parseInt(term));
            if (quote.getTermYears() != 10 && quote.getTermYears() != 15 && quote.getTermYears() != 20 && quote.getTermYears() != 30) {
                errors.put("termYears", "Select a 10, 15, 20, or 30-year term.");
            }
        } catch (NumberFormatException e) { errors.put("termYears", "Select a term length."); }
        if (!"M".equals(gender) && !"F".equals(gender)) errors.put("gender", "Select M or F.");
        else quote.setGender(gender);
        if (!"smoker".equals(tobacco) && !"non-smoker".equals(tobacco)) errors.put("tobaccoUse", "Select smoker or non-smoker.");
        else quote.setTobaccoUse(tobacco);
        return quote;
    }

    private void applyRate(Quote quote) throws Exception {
        Optional<Rate> rate = rates.findRate(quote.getAge(), quote.getGender(), quote.getTobaccoUse(), quote.getTermYears());
        if (!rate.isPresent()) throw new IllegalStateException("No matching actuarial rate was found.");
        quote.setRateId(rate.get().getId());
        quote.calculatePremiums(rate.get().getBaseRate());
    }

    private void returnToCalculator(HttpServletRequest request, HttpServletResponse response, Map<String, String> errors)
            throws ServletException, IOException {
        Map<String, String> form = new LinkedHashMap<>();
        for (String name : new String[] {"age", "coverageAmount", "termYears", "gender", "tobaccoUse"}) form.put(name, clean(request.getParameter(name)));
        request.setAttribute("errors", errors);
        request.setAttribute("form", form);
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    private String currentUser(HttpServletRequest request) {
        Object value = request.getSession(false) == null ? null : request.getSession(false).getAttribute("user");
        return value instanceof String ? (String) value : null;
    }

    private String clean(String value) { return value == null ? "" : value.trim(); }
    private void redirect(HttpServletResponse response, HttpServletRequest request, String path) throws IOException {
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + path));
    }
}
