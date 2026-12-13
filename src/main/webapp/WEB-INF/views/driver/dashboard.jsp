<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Dashboard"/>
    <jsp:param name="css" value="driver"/>
    <jsp:param name="nav" value="dashboard"/>
</jsp:include>

<main class="site-main page">
    <div class="container">
        <div class="page-header">
            <p class="eyebrow">Driver dashboard</p>
            <h1>Welcome back, <c:out value="${dashboard.fullName}"/></h1>
            <p>Here is an overview of your vehicles and rides.</p>
        </div>

        <jsp:include page="/WEB-INF/views/common/flash.jsp"/>

        <section class="stats-grid" aria-label="Statistics">
            <div class="stat-card highlight"><span class="stat-label">Upcoming rides</span><span class="stat-value">${dashboard.upcomingRides}</span></div>
            <div class="stat-card"><span class="stat-label">Active rides</span><span class="stat-value">${dashboard.activeRides}</span></div>
            <div class="stat-card"><span class="stat-label">Rides published</span><span class="stat-value">${dashboard.totalRides}</span></div>
            <div class="stat-card"><span class="stat-label">Vehicles</span><span class="stat-value">${dashboard.totalVehicles}</span></div>
        </section>

        <section class="action-grid" aria-label="Quick actions">
            <a class="action-card" href="<c:url value='/driver/rides/new'/>"><strong>Publish a ride</strong><span>Offer seats on your next trip</span></a>
            <a class="action-card" href="<c:url value='/driver/rides'/>"><strong>My rides</strong><span>View, edit or cancel your rides</span></a>
            <a class="action-card" href="<c:url value='/driver/vehicles'/>"><strong>Manage vehicles</strong><span>Add or update your vehicles</span></a>
        </section>

        <section class="card" aria-labelledby="upcoming-title">
            <h2 class="card-title" id="upcoming-title">Next upcoming rides</h2>
            <c:choose>
                <c:when test="${empty dashboard.nextRides}">
                    <div class="empty-state">
                        <h2>No upcoming rides</h2>
                        <p>Publish a ride and passengers on your route can find it.</p>
                        <a class="btn btn-primary" href="<c:url value='/driver/rides/new'/>">Publish a ride</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <ul class="upcoming-list">
                        <c:forEach var="r" items="${dashboard.nextRides}">
                            <li class="upcoming-item">
                                <div>
                                    <strong><c:out value="${r.source}"/> &rarr; <c:out value="${r.destination}"/></strong>
                                    <small><c:out value="${r.departureDate}"/> at <c:out value="${r.departureTime}"/></small>
                                </div>
                                <div>
                                    <strong>${r.availableSeats}/${r.totalSeats} seats free</strong>
                                    <small>&#8377;<fmt:formatNumber value="${r.pricePerSeat}" minFractionDigits="2" maxFractionDigits="2"/> per seat</small>
                                </div>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>