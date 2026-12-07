<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/includes/header.jsp" %>
<section class="narrow-panel panel">
    <p class="eyebrow">Save, revisit, compare</p>
    <h1>Welcome to TermShield</h1>
    <p>Log in to keep quotes separate from every other user. A demonstration account is <code>demo</code> / <code>termshield</code>.</p>
    <p class="field-error" role="alert">${loginError}</p>
    <form class="stacked-form" action="<%= response.encodeURL(request.getContextPath() + "/login") %>" method="post">
        <label>Username <input name="username" autocomplete="username" pattern="[A-Za-z0-9_.-]{3,40}" value="${rememberedUsername}" required></label>
        <label>Password <input name="password" type="password" autocomplete="current-password" minlength="6" maxlength="72" required></label>
        <label class="check-label"><input name="rememberMe" type="checkbox"> Remember me for 7 days</label>
        <div class="button-row"><button class="button primary" name="mode" value="login" type="submit">Log in</button><button class="button secondary" name="mode" value="register" type="submit">Create account</button></div>
    </form>
</section>
<%@ include file="/WEB-INF/views/includes/footer.jsp" %>
