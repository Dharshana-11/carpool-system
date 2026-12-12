
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Ride Details | Carpool</title>

    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Oswald:wght@400;500;600&family=Playfair+Display:wght@600;700&display=swap" rel="stylesheet">

    <style>
        :root {
            --background: #F1FDBC;
            --dark: #262D0E;
            --primary: #BEE626;
            --text: #141412;
            --sage: #D0D49F;
        }

        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            background: var(--background);
            color: var(--text);
            font-family: 'Inter', sans-serif;
        }

        nav {
            background: var(--dark);
            padding: 20px 8%;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .logo {
            color: var(--primary);
            font-family: 'Playfair Display', serif;
            font-size: 27px;
            font-weight: 700;
        }

        nav a {
            color: white;
            text-decoration: none;
        }

        .container {
            max-width: 850px;
            margin: 55px auto;
            padding: 0 20px;
        }

        h1 {
            font-family: 'Playfair Display', serif;
            color: var(--dark);
            font-size: 42px;
            margin-bottom: 25px;
        }

        .card {
            background: white;
            padding: 30px;
            border-radius: 16px;
            border: 1px solid var(--sage);
            margin-bottom: 22px;
        }

        h2 {
            font-family: 'Oswald', sans-serif;
            color: var(--dark);
            margin-bottom: 20px;
            font-size: 22px;
        }

        .route {
            font-family: 'Playfair Display', serif;
            font-size: 25px;
            font-weight: 700;
            color: var(--dark);
            margin-bottom: 18px;
        }

        .info {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 22px;
        }

        .info-item {
            padding: 14px;
            background: var(--background);
            border-radius: 9px;
        }

        .info-item span {
            display: block;
            font-size: 12px;
            color: #555;
            margin-bottom: 7px;
        }

        .info-item strong {
            font-size: 15px;
        }

        .description {
            line-height: 1.7;
            color: #555;
        }

        .price {
            font-size: 27px;
            color: var(--dark);
            font-weight: 700;
        }

        .book-btn {
            display: block;
            width: 100%;
            padding: 16px;
            background: var(--primary);
            color: var(--dark);
            border: none;
            border-radius: 9px;
            font-weight: 700;
            font-size: 15px;
            text-align: center;
            text-decoration: none;
            cursor: pointer;
        }

        .book-btn:hover {
            background: var(--dark);
            color: white;
        }

        .back {
            display: inline-block;
            margin-bottom: 22px;
            color: var(--dark);
            text-decoration: none;
            font-weight: 600;
        }

        @media(max-width: 600px) {
            .info {
                grid-template-columns: 1fr;
            }

            h1 {
                font-size: 33px;
            }

            .card {
                padding: 22px;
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

    <a class="back"
       href="${pageContext.request.contextPath}/rides/search">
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

</body>
</html>
