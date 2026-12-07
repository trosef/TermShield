<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/includes/header.jsp" %>
<section class="result-heading">
    <p class="eyebrow">Your modeled protection</p>
    <h1>Your term life estimate</h1>
    <p>These figures are calculated from rate row <code>${quote.rateId}</code>.</p>
</section>

<section class="three-panel result-grid">
    <article class="panel">
        <h2>Input parameters</h2>
        <dl class="details">
            <dt>Coverage</dt><dd>$${quote.coverageAmount}</dd>
            <dt>Age</dt><dd>${quote.age}</dd>
            <dt>Gender</dt><dd>${quote.gender}</dd>
            <dt>Tobacco use</dt><dd>${quote.tobaccoUse}</dd>
            <dt>Term</dt><dd>${quote.termYears} years</dd>
            <dt>Rate row</dt><dd><code>${quote.rateId}</code></dd>
        </dl>
    </article>
    <article class="panel premium-panel">
        <h2>Premium breakdown</h2>
        <p class="premium-label">Estimated monthly premium</p>
        <p class="premium-money">$${quote.monthlyPremium}</p>
        <dl class="details emphasis">
            <dt>Annual premium</dt><dd>$${quote.annualPremium}</dd>
            <dt>Full-term cost</dt><dd>$${quote.totalTermCost}</dd>
        </dl>
        <form class="save-form ${empty sessionScope.user ? 'hidden' : ''}" action="<%= response.encodeURL(request.getContextPath() + "/quote") %>" method="post">
            <input type="hidden" name="age" value="${quote.age}">
            <input type="hidden" name="coverageAmount" value="${quote.coverageAmount}">
            <input type="hidden" name="termYears" value="${quote.termYears}">
            <input type="hidden" name="gender" value="${quote.gender}">
            <input type="hidden" name="tobaccoUse" value="${quote.tobaccoUse}">
            <button class="button primary" name="action" value="save" type="submit">Save quote</button>
        </form>
        <p class="login-note ${empty sessionScope.user ? '' : 'hidden'}">Log in to save and compare this quote.</p>
    </article>
    <article class="panel visual-panel">
        <h2>Visual comparison</h2>
        <p class="muted">Your selection is highlighted against typical relative term lengths.</p>
        <div class="horizontal-bars" data-selected-term="${quote.termYears}">
            <div class="${quote.termYears == 10 ? 'active' : ''}"><span>10 years</span><i class="w-10"></i></div>
            <div class="${quote.termYears == 15 ? 'active' : ''}"><span>15 years</span><i class="w-15"></i></div>
            <div class="${quote.termYears == 20 ? 'active' : ''}"><span>20 years</span><i class="w-20"></i></div>
            <div class="${quote.termYears == 30 ? 'active' : ''}"><span>30 years</span><i class="w-30"></i></div>
        </div>
        <p class="fine-print">Actual premiums reflect your selected rate, not these illustrative comparison bars.</p>
    </article>
</section>
<div class="result-actions">
    <a class="button secondary" href="<%= response.encodeURL(request.getContextPath() + "/") %>">Adjust calculation</a>
    <a class="button secondary ${empty sessionScope.user ? 'hidden' : ''}" href="<%= response.encodeURL(request.getContextPath() + "/my-quotes") %>">View my quotes</a>
</div>
<%@ include file="/WEB-INF/views/includes/footer.jsp" %>
