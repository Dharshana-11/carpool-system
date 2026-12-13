<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Ride Details"/>
    <jsp:param name="css" value="bookings"/>
    <jsp:param name="nav" value="rides"/>
</jsp:include>
<main class="site-main page">
    <div class="container m3-narrow">
        <a href="<c:url value='/rides/search'/>">&larr; Back to search</a>
        <div class="page-header"><h1>Ride details</h1></div>
        <jsp:include page="/WEB-INF/views/common/flash.jsp"/>

        <section class="card m3-section">
            <h2 class="card-title">Journey</h2>
            <h2><c:out value="${ride.source}"/> &rarr; <c:out value="${ride.destination}"/></h2>
            <p>Date: <c:out value="${ride.departureDate}"/></p>
            <p>Time: <c:out value="${ride.departureTime}"/></p>
            <p>Available seats: ${ride.availableSeats}</p>
            <p class="m3-amount">&#8377;<c:out value="${ride.pricePerSeat}"/> per seat</p>
            <p><c:out value="${ride.description}"/></p>
        </section>

        <section class="card m3-section">
            <h2 class="card-title">Driver and vehicle</h2>
            <p>Driver: <c:out value="${ride.driver.fullName}"/></p>
            <p>Rating: <c:out value="${driverRating}"/></p>
            <c:if test="${not empty pageContext.request.userPrincipal}">
                <p><a href="<c:url value='/reviews/user/${ride.driver.userId}'/>">Read driver reviews</a></p>
            </c:if>
            <p>Vehicle: <c:out value="${ride.vehicle.vehicleModel}"/> (<c:out value="${ride.vehicle.vehicleType}"/>)</p>
            <p>Number: <c:out value="${ride.vehicle.vehicleNumber}"/></p>
            <p>Seating capacity: ${ride.vehicle.seatingCapacity}</p>
        </section>

        <section class="card">
            <h2 class="card-title">Booking</h2>
            <c:if test="${not empty booking}">
                <p>Your booking: <span class="m3-badge m3-${booking.status}"><c:out value="${booking.status}"/></span>
                    <a href="<c:url value='/bookings/my-bookings'/>">View my bookings</a></p>
            </c:if>
            <c:choose>
                <c:when test="${ownRide}"><p>This is your own ride.</p></c:when>
                <c:when test="${not open}"><p>This ride is not accepting bookings.</p></c:when>
                <c:when test="${empty pageContext.request.userPrincipal}">
                    <a class="btn btn-primary btn-block" href="<c:url value='/login'/>">Log in to book</a>
                </c:when>
                <c:when test="${canRequest}">
                    <form method="post" action="<c:url value='/bookings'/>">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        <input type="hidden" name="rideId" value="${ride.rideId}">
                        <div class="form-group">
                            <label for="seatsRequested">Seats required</label>
                            <input class="form-control" type="number" id="seatsRequested" name="seatsRequested"
                                   min="1" max="${ride.availableSeats}" value="1" required>
                        </div>
                        <button type="submit" class="btn btn-primary btn-block">Request to book</button>
                    </form>
                </c:when>
            </c:choose>
        </section>
    </div>
</main>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>