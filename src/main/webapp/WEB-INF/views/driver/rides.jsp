<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="My rides"/>
    <jsp:param name="css" value="driver"/>
    <jsp:param name="nav" value="myrides"/>
</jsp:include>

<main class="site-main page">
    <div class="container">
        <div class="page-header-row">
            <div class="page-header">
                <p class="eyebrow">Driver</p>
                <h1>My published rides</h1>
            </div>
            <a class="btn btn-primary" href="<c:url value='/driver/rides/new'/>">Publish a ride</a>
        </div>

        <jsp:include page="/WEB-INF/views/common/flash.jsp"/>

        <c:choose>
            <c:when test="${empty rides}">
                <div class="empty-state">
                    <h2>No rides yet</h2>
                    <p>Publish your first ride and let passengers find it.</p>
                    <a class="btn btn-primary" href="<c:url value='/driver/rides/new'/>">Publish a ride</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="item-grid">
                    <c:forEach var="r" items="${rides}">
                        <article class="item-card">
                            <div class="item-top">
                                <h2><c:out value="${r.source}"/> &rarr; <c:out value="${r.destination}"/></h2>
                                <span class="badge badge-${fn:toLowerCase(r.status)}"><c:out value="${r.status}"/></span>
                            </div>

                            <c:if test="${not empty r.stops}">
                                <p class="ride-via"><strong>Via:</strong> <c:forEach var="stop" items="${r.stops}" varStatus="st"><c:if test="${not st.first}">, </c:if><c:out value="${stop}"/></c:forEach></p>
                            </c:if>

                            <dl class="meta-grid">
                                <div><dt>Date</dt><dd><c:out value="${r.departureDate}"/></dd></div>
                                <div><dt>Time</dt><dd><c:out value="${r.departureTime}"/></dd></div>
                                <div><dt>Vehicle</dt><dd><c:out value="${r.vehicleLabel}"/></dd></div>
                                <div><dt>Seats available</dt><dd>${r.availableSeats} of ${r.totalSeats}</dd></div>
                                <div><dt>Price per seat</dt><dd>&#8377;<fmt:formatNumber value="${r.pricePerSeat}" minFractionDigits="2" maxFractionDigits="2"/></dd></div>
                            </dl>

                            <c:if test="${not empty r.description}">
                                <p class="ride-note"><c:out value="${r.description}"/></p>
                            </c:if>

                            <c:if test="${r.active}">
                                <div class="item-actions">
                                    <a class="btn btn-secondary btn-small" href="<c:url value='/driver/rides/${r.rideId}/edit'/>">Edit</a>
                                    <form class="inline-form" method="post"
                                          action="<c:url value='/driver/rides/${r.rideId}/cancel'/>"
                                          data-confirm="Cancel this ride? Passengers will no longer be able to book it.">
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                        <button type="submit" class="btn btn-danger-outline btn-small">Cancel ride</button>
                                    </form>
                                </div>
                            </c:if>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>