<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Ride Details"/>
    <jsp:param name="css" value="ride-details"/>
    <jsp:param name="nav" value="rides"/>
</jsp:include>

<style>

    .details-container {
        width: 100%;
        max-width: 850px;
        margin: 55px auto;
        padding: 0 20px;
    }

    .details-container h1 {
        font-family: var(--font-heading);
        color: var(--color-dark-olive);
        font-size: 42px;
        margin-bottom: 25px;
    }

    .details-container .card {
        background: var(--color-white);
        padding: 30px;
        border-radius: 16px;
        border: 1px solid var(--color-muted);
        margin-bottom: 22px;
    }

    .details-container h2 {
        font-family: var(--font-section);
        color: var(--color-dark-olive);
        margin-bottom: 20px;
        font-size: 22px;
    }

    .details-container .route {
        font-family: var(--font-heading);
        font-size: 25px;
        font-weight: 700;
        color: var(--color-dark-olive);
        margin-bottom: 18px;
    }

    .details-container .info {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 22px;
    }

    .details-container .info-item {
        padding: 14px;
        background: var(--color-background);
        border-radius: 9px;
    }

    .details-container .info-item span {
        display: block;
        font-size: 12px;
        color: #555;
        margin-bottom: 7px;
    }

    .details-container .info-item strong {
        font-size: 15px;
    }

    .details-container .description {
        line-height: 1.7;
        color: #555;
    }

    .details-container .price {
        font-size: 27px;
        color: var(--color-dark-olive);
        font-weight: 700;
    }

    .details-container .book-btn {
        display: block;
        width: 100%;
        padding: 16px;
        background: var(--color-primary);
        color: var(--color-dark-olive);
        border: none;
        border-radius: 9px;
        font-weight: 700;
        font-size: 15px;
        text-align: center;
        text-decoration: none;
        cursor: pointer;
    }

    .details-container .book-btn:hover {
        background: var(--color-dark-olive);
        color: white;
    }

    .details-container .back {
        display: inline-block;
        margin-bottom: 22px;
        color: var(--color-dark-olive);
        text-decoration: none;
        font-weight: 600;
    }

    @media(max-width: 600px) {
        .details-container .info {
            grid-template-columns: 1fr;
        }

        .details-container h1 {
            font-size: 33px;
        }

        .details-container .card {
            padding: 22px;
        }
    }

</style>

<main class="details-container">

    <a class="back"
       href="<c:url value='/rides/search'/>">
        ← Back to Search
    </a>

    <h1>Ride Details</h1>

    <div class="card">

        <h2>JOURNEY INFORMATION</h2>

        <div class="route">
            ${ride.source} → ${ride.destination}
        </div>

        <div class="info">

            <div class="info-item">
                <span>Departure Date</span>
                <strong>${ride.departureDate}</strong>
            </div>

            <div class="info-item">
                <span>Departure Time</span>
                <strong>${ride.departureTime}</strong>
            </div>

            <div class="info-item">
                <span>Available Seats</span>
                <strong>${ride.availableSeats}</strong>
            </div>

            <div class="info-item">
                <span>Price Per Seat</span>
                <strong>₹ ${ride.pricePerSeat}</strong>
            </div>

        </div>

    </div>

    <div class="card">

        <h2>DRIVER INFORMATION</h2>

        <div class="info">

            <div class="info-item">
                <span>Driver Name</span>
                <strong>${ride.driver.fullName}</strong>
            </div>

            <div class="info-item">
                <span>Driver Email</span>
                <strong>${ride.driver.email}</strong>
            </div>

        </div>

    </div>

    <div class="card">

        <h2>VEHICLE INFORMATION</h2>

        <div class="info">

            <div class="info-item">
                <span>Vehicle Model</span>
                <strong>${ride.vehicle.vehicleModel}</strong>
            </div>

            <div class="info-item">
                <span>Vehicle Number</span>
                <strong>${ride.vehicle.vehicleNumber}</strong>
            </div>

            <div class="info-item">
                <span>Vehicle Type</span>
                <strong>${ride.vehicle.vehicleType}</strong>
            </div>

            <div class="info-item">
                <span>Seating Capacity</span>
                <strong>${ride.vehicle.seatingCapacity}</strong>
            </div>

        </div>

    </div>

    <div class="card">

        <h2>ADDITIONAL INFORMATION</h2>

        <p class="description">
            ${ride.description}
        </p>

    </div>

    <button class="book-btn" type="button"
            onclick="alert('Booking integration will be connected with Member 3.')">
        REQUEST TO BOOK
    </button>

</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>