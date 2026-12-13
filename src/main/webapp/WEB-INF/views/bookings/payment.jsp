<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Payments"/>
    <jsp:param name="css" value="bookings"/>
    <jsp:param name="nav" value="bookings"/>
</jsp:include>
<main class="site-main page">
    <div class="container">
        <div class="page-header"><h1>Payments</h1><p>Simulation only. No real money is transferred.</p></div>
        <jsp:include page="/WEB-INF/views/common/booking-tabs.jsp"/>
        <jsp:include page="/WEB-INF/views/common/flash.jsp"/>
        <c:choose>
            <c:when test="${not empty payment}">
                <section class="card m3-narrow">
                    <span class="m3-badge m3-${payment.status}"><c:out value="${payment.status}"/></span>
                    <h2><c:out value="${payment.route}"/></h2>
                    <p>Seats: ${payment.seats}</p>
                    <p class="m3-amount">&#8377;<fmt:formatNumber value="${payment.amount}" minFractionDigits="2" maxFractionDigits="2"/></p>
                    <c:if test="${not empty payment.method}"><p>Method: <c:out value="${payment.method}"/></p></c:if>
                    <c:if test="${not empty payment.paymentDate}"><p>Date: <c:out value="${payment.paymentDate}"/></p></c:if>
                    <c:if test="${payment.payable}">
                        <form method="post" action="<c:url value='/payments/${payment.bookingId}'/>">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                            <div class="form-group">
                                <label for="paymentMethod">Payment method</label>
                                <select class="form-control" id="paymentMethod" name="paymentMethod" required>
                                    <c:forEach var="m" items="${methods}"><option value="${m}">${m}</option></c:forEach>
                                </select>
                            </div>
                            <div class="form-group">
                                <label for="outcome">Simulated result</label>
                                <select class="form-control" id="outcome" name="outcome">
                                    <option value="success">Success</option>
                                    <option value="failure">Failure</option>
                                </select>
                            </div>
                            <button type="submit" class="btn btn-primary btn-block">Pay now</button>
                        </form>
                    </c:if>
                </section>
            </c:when>
            <c:otherwise>
                <c:if test="${empty payments}"><div class="card">No payments yet.</div></c:if>
                <c:forEach var="p" items="${payments}">
                    <div class="card m3-row m3-section">
                        <span><strong><c:out value="${p.route}"/></strong><br>
                            &#8377;<fmt:formatNumber value="${p.amount}" minFractionDigits="2" maxFractionDigits="2"/>
                            <c:out value="${p.paymentDate}"/></span>
                        <span class="m3-badge m3-${p.status}"><c:out value="${p.status}"/></span>
                        <a class="btn btn-secondary" href="<c:url value='/payments/${p.bookingId}'/>">${p.payable ? 'Pay' : 'Details'}</a>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>
</main>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>