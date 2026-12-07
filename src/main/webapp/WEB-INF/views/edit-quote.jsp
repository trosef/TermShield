<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/includes/header.jsp" %>
<section class="narrow-panel panel">
    <p class="eyebrow">Saved quote ${quote.id}</p>
    <h1>Edit quote</h1>
    <form class="stacked-form" action="<%= response.encodeURL(request.getContextPath() + "/quote") %>" method="post">
        <input type="hidden" name="id" value="${quote.id}">
        <label>Age <input name="age" type="number" min="18" max="65" value="${quote.age}" required></label>
        <label>Coverage amount <input name="coverageAmount" type="number" min="100000" max="2000000" step="25000" value="${quote.coverageAmount}" required></label>
        <label>Term <select name="termYears"><option value="10" ${quote.termYears == 10 ? 'selected' : ''}>10 years</option><option value="15" ${quote.termYears == 15 ? 'selected' : ''}>15 years</option><option value="20" ${quote.termYears == 20 ? 'selected' : ''}>20 years</option><option value="30" ${quote.termYears == 30 ? 'selected' : ''}>30 years</option></select></label>
        <label>Gender <select name="gender"><option value="M" ${quote.gender == 'M' ? 'selected' : ''}>M</option><option value="F" ${quote.gender == 'F' ? 'selected' : ''}>F</option></select></label>
        <label>Tobacco use <select name="tobaccoUse"><option value="non-smoker" ${quote.tobaccoUse == 'non-smoker' ? 'selected' : ''}>Non-smoker</option><option value="smoker" ${quote.tobaccoUse == 'smoker' ? 'selected' : ''}>Smoker</option></select></label>
        <button class="button primary" name="action" value="update" type="submit">Recalculate and update</button>
    </form>
</section>
<%@ include file="/WEB-INF/views/includes/footer.jsp" %>
