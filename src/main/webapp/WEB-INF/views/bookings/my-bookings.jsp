<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="My Bookings"/>
    <jsp:param name="css" value="bookings"/>
    <jsp:param name="nav" value="bookings"/>
</jsp:include>
<main class="site-main page">
    <div class="container">
        <div class="page-header"><h1>My bookings</h1><p>Your requests and their status.</p></div>
        <jsp:include page="/WEB-INF/views/common/booking-tabs.jsp"/>
        <jsp:include page="/WEB-INF/views/common/flash.jsp"/>
        <c:if test="${empty bookings}">
            <div class="card">You have no bookings yet. <a href="<c:url value='/rides/search'/>">Find a ride</a></div>
        </c:if>
        <div class="m3-grid">
            <c:forEach var="b" items="${bookings}">
                <article class="card">
                    <span class="m3-badge m3-${b.status}"><c:out value="${b.status}"/></span>
                    <h2><c:out value="${b.route}"/></h2>
                    <p><c:out value="${b.departure}"/></p>
                    <p>Driver: <a href="<c:url value='/reviews/user/${b.driverId}'/>"><c:out value="${b.driverName}"/></a></p>
                    <p>${b.seats} seat(s), &#8377;<fmt:formatNumber value="${b.amount}" minFractionDigits="2" maxFractionDigits="2"/></p>
                    <c:if test="${not empty b.paymentStatus}"><p>Payment: <c:out value="${b.paymentStatus}"/></p></c:if>
                    <c:if test="${b.rideStatus == 'CANCELLED'}"><p>The driver cancelled this ride.</p></c:if>
                    <div class="card-actions">
                        <a class="btn btn-secondary" href="<c:url value='/rides/details/${b.rideId}'/>">View ride</a>
                        <c:if test="${b.payable}">
                            <a class="btn btn-primary" href="<c:url value='/payments/${b.bookingId}'/>">Pay now</a>
                        </c:if>
                        <c:if test="${b.status == 'COMPLETED'}">
                            <a class="btn btn-outline" href="<c:url value='/reviews'/>">Review</a>
                        </c:if>
                        <c:if test="${b.cancellable}">
                            <form method="post" action="<c:url value='/bookings/${b.bookingId}/cancel'/>" data-confirm="Cancel this booking?">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <button type="submit" class="btn btn-outline">Cancel booking</button>
                            </form>
                        </c:if>
                    </div>
                </article>
            </c:forEach>
        </div>
    </div>
</main>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>