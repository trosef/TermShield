<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String termshieldContext = request.getContextPath();
    boolean termshieldLoggedIn = session != null && session.getAttribute("user") != null;
    String termshieldAccountUrl = termshieldLoggedIn
            ? response.encodeURL(termshieldContext + "/logout?clearRemember=true")
            : response.encodeURL(termshieldContext + "/login");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="description" content="TermShield term life insurance calculator">
    <title>TermShield | Term Life Calculator</title>
    <link rel="stylesheet" href="<%= response.encodeURL(termshieldContext + "/assets/styles.css") %>">
</head>
<body>
<header class="site-header">
    <a class="brand" href="<%= response.encodeURL(termshieldContext + "/") %>">Term<span>Shield</span></a>
    <nav aria-label="Primary navigation">
        <a href="<%= response.encodeURL(termshieldContext + "/") %>">Calculator</a>
        <a href="<%= response.encodeURL(termshieldContext + "/my-quotes") %>">My Quotes</a>
        <a href="<%= termshieldAccountUrl %>">${empty sessionScope.user ? 'Login' : 'Logout'}</a>
    </nav>
    <span class="user-badge">${empty sessionScope.user ? 'Guest' : sessionScope.user}</span>
</header>
<main class="site-main">
