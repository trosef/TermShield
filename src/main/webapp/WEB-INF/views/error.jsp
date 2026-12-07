<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ include file="/WEB-INF/views/includes/header.jsp" %>
<section class="narrow-panel panel error-panel">
    <p class="eyebrow">TermShield</p>
    <h1>We couldn’t complete that request.</h1>
    <p>The page may not exist, or a temporary problem occurred. Your saved data has not been changed.</p>
    <a class="button primary" href="<%= response.encodeURL(request.getContextPath() + "/") %>">Return to calculator</a>
</section>
<%@ include file="/WEB-INF/views/includes/footer.jsp" %>
