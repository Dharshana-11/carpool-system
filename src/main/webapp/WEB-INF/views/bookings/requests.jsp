<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Ride Requests"/>
    <jsp:param name="css" value="bookings"/>
    <jsp:param name="nav" value="bookings"/>
</jsp:include>
<main class="site-main page">
    <div class="container">
        <div class="page-header"><h1>Ride requests</h1><p>Manage bookings for the rides you drive.</p></div>
        <jsp:include page="/WEB-INF/views/common/booking-tabs.jsp"/>
        <jsp:include page="/WEB-INF/views/common/flash.jsp"/>

        <section class="card m3-section">
            <h2 class="card-title">Your active rides</h2>
            <c:if test="${empty activeRides}"><p>No active rides.</p></c:if>
            <c:forEach var="r" items="${activeRides}">
                <div class="m3-row">
                    <span><strong><c:out value="${r.route}"/></strong><br><c:out value="${r.departure}"/></span>
                    <c:choose>
                        <c:when test="${r.completable}">
                            <form method="post" action="<c:url value='/bookings/rides/${r.rideId}/complete'/>" data-confirm="Mark this ride as completed?">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <button type="submit" class="btn btn-primary">Mark completed</button>
                            </form>
                        </c:when>
                        <c:otherwise><span>Can be completed after departure</span></c:otherwise>
                    </c:choose>
                </div>
            </c:forEach>
        </section>

        <c:if test="${empty bookings}"><div class="card">No booking requests yet.</div></c:if>
        <div class="m3-grid">
            <c:forEach var="b" items="${bookings}">
                <article class="card">
                    <span class="m3-badge m3-${b.status}"><c:out value="${b.status}"/></span>
                    <h2><c:out value="${b.route}"/></h2>
                    <p><c:out value="${b.departure}"/></p>
                    <p>Passenger: <a href="<c:url value='/reviews/user/${b.passengerId}'/>"><c:out value="${b.passengerName}"/></a></p>
                    <p>${b.seats} seat(s), &#8377;<fmt:formatNumber value="${b.amount}" minFractionDigits="2" maxFractionDigits="2"/></p>
                    <c:if test="${not empty b.paymentStatus}"><p>Payment: <c:out value="${b.paymentStatus}"/></p></c:if>
                    <c:if test="${b.status == 'PENDING' && b.rideStatus == 'ACTIVE'}">
                        <div class="card-actions">
                            <form method="post" action="<c:url value='/bookings/${b.bookingId}/accept'/>">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <button type="submit" class="btn btn-primary">Accept</button>
                            </form>
                            <form method="post" action="<c:url value='/bookings/${b.bookingId}/reject'/>" data-confirm="Reject this request?">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <button type="submit" class="btn btn-outline">Reject</button>
                            </form>
                        </div>
                    </c:if>
                </article>
            </c:forEach>
        </div>
    </div>
</main>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>