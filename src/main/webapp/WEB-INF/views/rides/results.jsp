
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Available Rides | Carpool</title>

    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Oswald:wght@400;500;600&family=Playfair+Display:wght@600;700&display=swap" rel="stylesheet">

    <style>
        :root {
            --background: #F1FDBC;
            --dark: #262D0E;
            --primary: #BEE626;
            --text: #141412;
            --card: #D0D49F;
        }

        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
        }

        body {
            background: var(--background);
            color: var(--text);
            font-family: 'Inter', sans-serif;
        }

        nav {
            background: var(--dark);
            color: white;
            padding: 20px 8%;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .logo {
            font-family: 'Playfair Display', serif;
            font-size: 26px;
            font-weight: 700;
        }

        nav a {
            color: white;
            text-decoration: none;
        }

        .container {
            width: 84%;
            max-width: 1100px;
            margin: 55px auto;
        }

        h1 {
            font-family: 'Playfair Display', serif;
            font-size: 42px;
            color: var(--dark);
            margin-bottom: 12px;
        }

        .subtitle {
            margin-bottom: 30px;
            color: #555;
        }

        .ride-card {
            background: white;
            border: 1px solid var(--card);
            border-radius: 14px;
            padding: 25px;
            margin-bottom: 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 20px;
            flex-wrap: wrap;
        }

        .route {
            font-family: 'Oswald', sans-serif;
            font-size: 23px;
            color: var(--dark);
            margin-bottom: 12px;
        }

        .details {
            line-height: 1.9;
            font-size: 14px;
        }

        .price {
            font-size: 22px;
            font-weight: 700;
            color: var(--dark);
        }

        .seats {
            font-size: 13px;
            margin-top: 8px;
        }

        .back-btn {
            display: inline-block;
            margin-top: 15px;
            background: var(--dark);
            color: white;
            padding: 12px 22px;
            border-radius: 7px;
            text-decoration: none;
            font-weight: 600;
        }

        .empty {
            background: white;
            border-radius: 14px;
            padding: 40px 25px;
            text-align: center;
        }

        .empty h2 {
            font-family: 'Playfair Display', serif;
            color: var(--dark);
            margin-bottom: 12px;
        }

        @media (max-width: 650px) {
            .container {
                width: 90%;
                margin: 35px auto;
            }

            h1 {
                font-size: 32px;
            }

            .ride-card {
                align-items: flex-start;
            }
        }
    </style>
</head>

<body>

<nav>
    <div class="logo">Carpool.</div>
    <a href="${pageContext.request.contextPath}/">Home</a>
</nav>

<main class="container">

    <h1>Available Rides</h1>
    <p class="subtitle">Here are the rides matching your search.</p>

    <c:choose>
        <c:when test="${not empty rides}">

            <c:forEach var="ride" items="${rides}">
                <div class="ride-card">

                    <div>
                        <div class="route">
                            ${ride.source} → ${ride.destination}
                        </div>

                        <div class="details">
                            <p><strong>Date:</strong> ${ride.departureDate}</p>
                            <p><strong>Departure:</strong> ${ride.departureTime}</p>
                            <p><strong>Driver:</strong> ${ride.driver.fullName}</p>
                            <p><strong>Vehicle:</strong> ${ride.vehicle.vehicleModel}</p>
                            <p><strong>Vehicle Number:</strong> ${ride.vehicle.vehicleNumber}</p>
                        </div>
                    </div>

                    <div>
                        <div class="price">
                            ₹ ${ride.pricePerSeat}
                        </div>

                        <a href="${pageContext.request.contextPath}/rides/details/${ride.rideId}"
   style="display:inline-block;
          margin-top:15px;
          padding:10px 18px;
          background:#BEE626;
          color:#262D0E;
          text-decoration:none;
          border-radius:7px;
          font-weight:600;">
    VIEW DETAILS →
</a>

                        <p class="seats">
                            ${ride.availableSeats} seats available
                        </p>
                    </div>

                </div>
            </c:forEach>

        </c:when>

        <c:otherwise>
            <div class="empty">
                <h2>No rides found</h2>
                <p>There are currently no rides matching your search.</p>
                <p>Try another date, route or number of seats.</p>
            </div>
        </c:otherwise>
    </c:choose>

    <a class="back-btn"
       href="${pageContext.request.contextPath}/rides/search">
        Modify Search
    </a>

</main>

</body>
</html>
