# CARPOOL SYSTEM

## Team Implementation Guide

**Technology Stack**

- Frontend: JSP, HTML, CSS, JavaScript
- Backend: Java, Spring Boot, Spring MVC
- Database: MySQL
- ORM: Hibernate / Spring Data JPA
- Security: Spring Security
- Build Tool: Maven

---

# 1. PROJECT OVERVIEW

The Carpool System is a web application that connects drivers and passengers travelling along similar routes.

Drivers can publish rides by specifying their source, destination, departure date, time, available seats and price per seat.

Passengers can search for rides, view ride details and request bookings.

Drivers can accept or reject booking requests. Once a booking is confirmed, the available seat count is updated.

The application also supports simulated payments and reviews between drivers and passengers.

A user can act as both a driver and a passenger. There are no mutually exclusive driver and passenger account types.

# 2. COMMON PROJECT ARCHITECTURE

All members must follow the same architecture.

```text
com.carpool.carpool/
│
├── CarpoolApplication.java
│
├── config/
│   └── SecurityConfig.java
│
├── controller/
│
├── entity/
│   ├── User.java
│   ├── Vehicle.java
│   ├── Ride.java
│   ├── RideStop.java
│   ├── Booking.java
│   ├── Payment.java
│   └── Review.java
│
├── repository/
│   ├── UserRepository.java
│   ├── VehicleRepository.java
│   ├── RideRepository.java
│   ├── RideStopRepository.java
│   ├── BookingRepository.java
│   ├── PaymentRepository.java
│   └── ReviewRepository.java
│
├── service/
│
└── dto/
    ├── auth/
    ├── user/
    ├── vehicle/
    ├── ride/
    ├── booking/
    ├── payment/
    └── review/
```

JSP files:

```text
src/main/webapp/WEB-INF/views/
│
├── home.jsp
│
├── auth/
│   ├── register.jsp
│   └── login.jsp
│
├── driver/
│   ├── dashboard.jsp
│   ├── profile.jsp
│   ├── vehicles.jsp
│   ├── add-vehicle.jsp
│   ├── rides.jsp
│   └── publish-ride.jsp
│
├── rides/
│   ├── search.jsp
│   └── details.jsp
│
└── bookings/
    ├── requests.jsp
    ├── my-bookings.jsp
    ├── payment.jsp
    └── reviews.jsp
```

## How the application works

Every feature should follow this flow:

1. User interacts with a JSP page.
2. Controller receives the HTTP request.
3. Controller passes the data to the appropriate service.
4. Service performs validation and business logic.
5. Repository retrieves or saves database records.
6. Controller returns a JSP view or redirects to another page.

Example:

A driver publishes a ride:

`publish-ride.jsp → DriverController → RideService → RideRepository → MySQL`

Do not put business logic directly inside controllers or JSP pages.

# 3. MEMBER 1 — AUTHENTICATION AND DRIVER MODULE

**Owner: Member 1**

This member handles user accounts, login, profiles, vehicles and ride publishing.

## A. Authentication

### Features to implement

1. User registration
2. User login
3. User logout
4. Password hashing
5. Session management
6. Access control for protected pages

### Files to create

Controllers:

- `AuthController.java`

Services:

- `UserService.java`

DTOs:

- `RegisterRequest.java`
- `UserProfileResponse.java`

JSP:

- `auth/register.jsp`
- `auth/login.jsp`

### Registration workflow

1. User opens the registration page.
2. Enters full name, email, phone number and password.
3. Registration form submits to `POST /register`.
4. Controller receives the form.
5. UserService checks whether email and phone are already registered.
6. Password is hashed using Spring Security's `PasswordEncoder`.
7. A new User entity is created.
8. UserRepository saves the user.
9. User is redirected to the login page.

### Login workflow

1. User opens `/login`.
2. Enters email and password.
3. Spring Security authenticates the credentials using the configured user lookup.
4. PasswordEncoder verifies the password.
5. On success, a session is established.
6. User is redirected to the appropriate page.

Use Spring Security's form-login mechanism rather than writing a second, independent password authentication system.

### URLs

| Method | URL         | Purpose                          |
| ------ | ----------- | -------------------------------- |
| GET    | `/register` | Registration page                |
| POST   | `/register` | Register user                    |
| GET    | `/login`    | Login page                       |
| POST   | `/login`    | Spring Security login processing |
| POST   | `/logout`   | Logout                           |

Note: Spring Security may handle login processing itself, depending on the configured login-processing URL.

## B. User Profile

### Features

- View personal details.
- Update full name and phone number.
- Display registered email.
- Display account information.

### Files

- `UserService.java`
- `UserProfileResponse.java`
- `ProfileController.java` or methods in `AuthController.java`
- `driver/profile.jsp`

The logged-in user's identity must come from Spring Security's authenticated principal, not from a user ID supplied by a form.

## C. Vehicle Management

A driver can register one or more vehicles.

### Features

1. Add a vehicle.
2. View registered vehicles.
3. Update vehicle information.
4. Select a vehicle while publishing a ride.

### Files

- `VehicleService.java`
- `VehicleRequest.java`
- `VehicleController.java`
- `driver/vehicles.jsp`
- `driver/add-vehicle.jsp`

### Vehicle fields

- Vehicle number
- Vehicle model
- Vehicle type
- Seating capacity

### URLs

| Method | URL                            | Purpose          |
| ------ | ------------------------------ | ---------------- |
| GET    | `/driver/vehicles`             | View vehicles    |
| GET    | `/driver/vehicles/new`         | Add vehicle form |
| POST   | `/driver/vehicles`             | Save vehicle     |
| GET    | `/driver/vehicles/{id}/edit`   | Edit form        |
| POST   | `/driver/vehicles/{id}/update` | Update vehicle   |

### Important validation

- Vehicle number must be unique.
- Seating capacity must be positive.
- A user can only modify their own vehicles.

## D. Ride Publishing and Management

### Features

1. Publish a new ride.
2. Add intermediate stops.
3. View published rides.
4. Edit ride details.
5. Cancel a ride.
6. View incoming booking requests through Member 3's module.

### Files

- `RideService.java`
- `RideCreateRequest.java`
- `RideController.java`
- `driver/dashboard.jsp`
- `driver/rides.jsp`
- `driver/publish-ride.jsp`

### Ride fields

- Selected vehicle
- Source
- Destination
- Departure date
- Departure time
- Total seats
- Price per seat
- Description
- Intermediate stops

### Publishing workflow

1. Driver opens the publish ride page.
2. Selects one of their registered vehicles.
3. Enters source, destination, date and time.
4. Enters the number of seats offered.
5. Enters the price per seat.
6. Adds optional intermediate stops.
7. Submits the form.
8. RideService validates the data.
9. Ride is saved with `ACTIVE` status.
10. Intermediate stops are saved in the `ride_stops` table with their respective order.

### Important validation

- Selected vehicle must belong to the logged-in driver.
- Total seats must be positive.
- Total seats must not exceed the vehicle's available passenger seating capacity.
- Price must not be negative.
- Departure date and time must be valid.
- Source and destination must not be identical.
- Intermediate stops must be saved in the correct order.

The team must agree whether vehicle seating capacity includes the driver. Use one consistent convention throughout the project.

### URLs

| Method | URL                         | Purpose              |
| ------ | --------------------------- | -------------------- |
| GET    | `/driver/dashboard`         | Driver dashboard     |
| GET    | `/driver/rides`             | View published rides |
| GET    | `/driver/rides/new`         | Publish ride form    |
| POST   | `/driver/rides`             | Publish ride         |
| GET    | `/driver/rides/{id}/edit`   | Edit ride            |
| POST   | `/driver/rides/{id}/update` | Update ride          |
| POST   | `/driver/rides/{id}/cancel` | Cancel ride          |

## E. Expected output

The driver dashboard should display:

- Driver profile information.
- Registered vehicles.
- Published rides.
- Ride date and time.
- Available seats.
- Price per seat.
- Ride status.
- Incoming booking requests, linked to Member 3's functionality.

# 4. MEMBER 2 — RIDE SEARCH MODULE

**Owner: Member 2**

This member handles ride discovery, searching, filtering and viewing ride information.

Member 2 must use the existing `Ride` and `RideStop` entities. Do not create another Ride entity or table.

## A. Ride Search

### Features

1. Search rides by source.
2. Search rides by destination.
3. Search by departure date.
4. Filter by available seats.
5. Display matching rides.
6. View ride details.

### Files to create

Controller:

- `RideSearchController.java`

Service:

- `RideSearchService.java`

DTOs:

- `RideSearchRequest.java`
- `RideSummaryResponse.java`
- `RideDetailsResponse.java`

Repositories:

- Use existing `RideRepository`.
- Use existing `RideStopRepository`.
- Add custom query methods where necessary.

JSP:

- `rides/search.jsp`
- `rides/details.jsp`

### Search page

The search page should contain:

- Source location
- Destination location
- Departure date
- Number of passengers

Example:

Source: Chennai

Destination: Villupuram

Date: 15/01/2027

Seats required: 2

When the passenger submits the form, the application searches for suitable rides.

### URLs

| Method | URL             | Purpose        |
| ------ | --------------- | -------------- |
| GET    | `/rides`        | Search page    |
| GET    | `/rides/search` | Search results |
| GET    | `/rides/{id}`   | Ride details   |

## B. Search Logic

The search should consider:

- Ride source.
- Ride destination.
- Intermediate stops.
- Departure date.
- Available seats.
- Active ride status.

A ride should be considered only if the requested passenger count is less than or equal to the available seats.

### Intermediate stop matching

This is an important feature.

Example:

Driver's route:

Chennai → Chengalpattu → Tindivanam → Villupuram

Passenger's journey:

Chengalpattu → Tindivanam

This passenger should be able to find the ride even though their source and destination are not the driver's original source and destination.

### Suggested matching logic

1. Retrieve active rides on the selected date.
2. Retrieve the intermediate stops for those rides.
3. Construct the ordered route for each ride:

   Source → Stop 1 → Stop 2 → Destination

4. Find the passenger's source and destination in the route.
5. Check that the passenger's source appears before their destination.
6. Check available seats.
7. Return matching rides.

For example, if the route is:

`A → B → C → D`

Valid passenger journeys include:

- A → D
- B → D
- B → C
- A → C

An invalid journey would be C → B because it travels in the opposite direction.

For the initial project, location matching can use normalized text comparisons. This does not provide geographical or road-distance matching.

## C. Ride Details

When a passenger selects a ride, display:

- Driver name.
- Vehicle model.
- Vehicle type.
- Vehicle number, if appropriate.
- Source and destination.
- Intermediate stops.
- Departure date and time.
- Available seats.
- Price per seat.
- Description.
- Booking option.

The ride details page should not expose sensitive user information such as password hashes or private account data.

## D. Booking Integration

Member 2 does not implement booking persistence.

When the passenger clicks the booking button:

1. Display the number of seats requested.
2. Submit a POST request to Member 3's booking endpoint.
3. Member 3's BookingController receives the request.
4. BookingService creates a pending booking.

Suggested endpoint:

`POST /bookings`

Request fields:

- rideId
- seatsRequested

The passenger ID must be obtained from the authenticated session.

## E. Expected output

The search results page should display:

- Driver name.
- Source and destination.
- Departure date and time.
- Available seats.
- Price per seat.
- View details option.

The ride details page should display the full route and a booking form.

# 5. MEMBER 3 — BOOKING, PAYMENT AND REVIEW MODULE

**Owner: Member 3**

This member handles booking requests, confirmation, cancellation, seat availability, simulated payments and reviews.

## A. Booking Management

### Features

1. Create booking requests.
2. Display pending requests to drivers.
3. Accept booking requests.
4. Reject booking requests.
5. Display passenger booking history.
6. Cancel bookings.
7. Update available seats correctly.

### Files to create

Controller:

- `BookingController.java`

Service:

- `BookingService.java`

DTOs:

- `BookingCreateRequest.java`
- `BookingResponse.java`

JSP:

- `bookings/requests.jsp`
- `bookings/my-bookings.jsp`

### Booking workflow

Passenger creates a booking:

1. Passenger selects a ride.
2. Enters the number of seats required.
3. Booking request is submitted.
4. BookingService checks that the ride exists and is active.
5. Checks that the passenger is not the driver.
6. Checks that the requested seat count is positive.
7. Checks that the passenger does not already have an existing booking for the same ride.
8. Creates a booking with `PENDING` status.

Important: seats are not deducted when the booking is merely requested.

### Driver accepts a booking

1. Driver opens incoming booking requests.
2. Selects a pending booking.
3. Clicks Accept.
4. BookingService verifies that the logged-in user is the driver of the ride.
5. Checks that sufficient seats remain.
6. Updates the booking status to `CONFIRMED`.
7. Decreases the ride's available seat count.
8. Saves both changes in one database transaction.

If there are insufficient seats, the booking must not be confirmed.

Use `@Transactional` and an appropriate locking strategy to prevent two simultaneous confirmations from overbooking the ride.

### Driver rejects a booking

- Booking status changes from `PENDING` to `REJECTED`.
- Available seats remain unchanged.

### Passenger cancels a booking

- A pending booking can be cancelled without changing available seats.
- A confirmed booking can be cancelled according to the project's cancellation policy.
- If a confirmed booking is cancelled and the policy permits it, restore the reserved seats.

### URLs

| Method | URL                     | Purpose                    |
| ------ | ----------------------- | -------------------------- |
| POST   | `/bookings`             | Create booking             |
| GET    | `/bookings/requests`    | Driver's incoming requests |
| POST   | `/bookings/{id}/accept` | Accept booking             |
| POST   | `/bookings/{id}/reject` | Reject booking             |
| GET    | `/bookings/my-bookings` | Passenger booking history  |
| POST   | `/bookings/{id}/cancel` | Cancel booking             |

### Booking statuses

- PENDING
- CONFIRMED
- REJECTED
- CANCELLED
- COMPLETED

Only valid status transitions should be permitted.

## B. Payment Management

Payments are simulated. No real payment gateway is needed.

### Features

1. Display payment amount.
2. Select a simulated payment method.
3. Process simulated payment.
4. Update payment status.
5. Display payment history or details.

### Files

- `PaymentService.java`
- `PaymentController.java`
- `PaymentResponse.java`
- `bookings/payment.jsp`

### Payment calculation

Amount:

`Number of seats × Price per seat`

Example:

Seats requested = 2

Price per seat = ₹250

Total amount = ₹500

Use `BigDecimal` for monetary calculations.

### Payment workflow

1. Booking is confirmed.
2. A payment record is created with `PENDING` status.
3. Passenger opens the payment page.
4. Passenger selects a simulated payment method.
5. Passenger clicks Pay.
6. Application marks the payment as `PAID` for a successful simulation.
7. Payment date and method are saved.

For a simple college project, a simulated success/failure result is sufficient. Clearly indicate that no actual money is transferred.

A payment should only be processed for an eligible confirmed booking, and only by the passenger who owns that booking.

### Payment statuses

- PENDING
- PAID
- FAILED
- REFUNDED

## C. Review Management

Both drivers and passengers can review each other after a completed ride.

### Features

1. Submit a review.
2. Give a rating between 1 and 5.
3. Add an optional comment.
4. View reviews received by a user.

### Files

- `ReviewService.java`
- `ReviewController.java`
- `ReviewCreateRequest.java`
- `bookings/reviews.jsp`

### Review workflow

1. Ride is marked `COMPLETED`.
2. A participant opens the review page.
3. Selects the other participant.
4. Enters a rating and optional comment.
5. Submits the review.
6. ReviewService verifies that the reviewer and reviewee participated in the ride.
7. Checks that the reviewer and reviewee are different.
8. Checks that the ride is completed.
9. Checks that the same review has not already been submitted.
10. Saves the review.

### Review restrictions

- Rating must be between 1 and 5.
- A user cannot review themselves.
- Only participants can submit reviews.
- Reviews are allowed only after ride completion.
- A participant can review another participant only once per ride.

The team must implement a way to mark rides as completed, such as a driver action after the journey.

# 6. SHARED SERVICE CONTRACTS

These are the agreed service method signatures. Members can add helper methods when necessary.

## Member 1

### UserService

```java
register(RegisterRequest request)
getUserProfile(Long userId)
```

### VehicleService

```java
addVehicle(Long ownerId, VehicleRequest request)
getVehiclesByOwner(Long ownerId)
updateVehicle(Long vehicleId, VehicleRequest request)
```

### RideService

```java
publishRide(Long driverId, RideCreateRequest request)
updateRide(Long rideId, Long driverId, RideCreateRequest request)
cancelRide(Long rideId, Long driverId)
getRidesByDriver(Long driverId)
```

## Member 2

### RideSearchService

```java
searchRides(RideSearchRequest request)
getRideDetails(Long rideId)
```

## Member 3

### BookingService

```java
createBooking(Long passengerId, BookingCreateRequest request)
getBookingsByPassenger(Long passengerId)
getBookingsForDriver(Long driverId)
confirmBooking(Long bookingId, Long driverId)
rejectBooking(Long bookingId, Long driverId)
cancelBooking(Long bookingId, Long passengerId)
```

### PaymentService

```java
processSimulatedPayment(
    Long bookingId,
    Long passengerId,
    String paymentMethod
)

getPaymentByBooking(Long bookingId)
```

### ReviewService

```java
submitReview(Long reviewerId, ReviewCreateRequest request)
getReviewsForUser(Long userId)
```

# 7. COMMON DATABASE RULES

All members must follow these rules.

1. Use the existing seven entity classes.
2. Do not create duplicate database tables.
3. Use the existing repository interfaces.
4. Discuss changes to shared entities before making them.
5. Use `Long` for entity IDs.
6. Use `BigDecimal` for monetary values.
7. Use `LocalDate` for dates.
8. Use `LocalTime` for times.
9. Use `LocalDateTime` for timestamps.
10. Use DTOs for form submissions and response data.
11. Never store plain-text passwords.
12. Do not accept user identity from untrusted form fields.

## Important existing schema constraint

The bookings table has a unique constraint on `(ride_id, passenger_id)`.

Therefore, a passenger cannot create multiple booking rows for the same ride. If they cancel or are rejected and request again, the existing record must be reused and its status changed back to `PENDING`, provided the business rules allow it.

Do not remove or change this constraint independently.

# 8. GIT AND TEAM COLLABORATION

Each member works on a separate feature branch.

Branch names:

- Member 1: `feature/auth-driver`
- Member 2: `feature/ride-search`
- Member 3: `feature/bookings`

## Before starting work

Each member should run:

```powershell
git checkout main
git pull origin main
```

Create their branch:

```powershell
git checkout -b feature/auth-driver
```

Replace the branch name with the assigned branch.

## While working

Stage and commit changes regularly:

```powershell
git add .
git commit -m "Implement user registration"
git push -u origin feature/auth-driver
```

Create a Pull Request on GitHub to merge the feature branch into `main`.

Never independently modify shared entity classes or repository definitions without discussing the change with the team.

# 9. TESTING REQUIREMENTS

Each member should test their module before requesting a merge.

## Member 1 tests

- Register a new user.
- Attempt duplicate email registration.
- Attempt duplicate phone registration.
- Log in with correct credentials.
- Attempt login with incorrect credentials.
- Log out.
- Add a vehicle.
- Attempt to add a duplicate vehicle number.
- Publish a ride.
- Attempt to publish a ride using another user's vehicle.
- Edit and cancel a ride.

## Member 2 tests

- Search by source and destination.
- Search by departure date.
- Search with insufficient available seats.
- Search using an intermediate stop.
- Test source and destination order.
- View ride details.
- Test when no rides match the search.

## Member 3 tests

- Create a pending booking.
- Attempt to book one's own ride.
- Attempt to book more seats than are available.
- Accept a booking.
- Reject a booking.
- Verify seat counts after confirmation.
- Cancel a confirmed booking and verify seat restoration.
- Test simultaneous booking confirmations.
- Process a simulated payment.
- Attempt payment for another passenger's booking.
- Submit a valid review.
- Attempt a review before ride completion.
- Attempt duplicate reviews.

# 10. FINAL INTEGRATION TEST

Once all three modules are merged, test the complete application in this order:

1. Register two or more users.
2. Log in as one user.
3. Register a vehicle.
4. Publish a ride with intermediate stops.
5. Log out.
6. Log in as another user.
7. Search for the published ride.
8. Search using an intermediate stop.
9. View ride details.
10. Request a booking.
11. Log out and log in as the driver.
12. View the incoming booking request.
13. Accept the booking.
14. Verify that available seats decrease.
15. Log in as the passenger.
16. Complete the simulated payment.
17. Mark the ride as completed through the agreed workflow.
18. Submit a review.
19. Verify the review appears in the user's review history.

The application is considered integrated when this complete workflow works without manually modifying database records.

# 11. GENERAL DEVELOPMENT GUIDELINES

- Use meaningful class and method names.
- Keep controllers small.
- Put business logic in services.
- Use repositories for database operations.
- Use DTOs for form input and displayed data.
- Validate input using Jakarta Bean Validation where appropriate.
- Use `@Transactional` for operations involving multiple database updates.
- Handle exceptions and display useful messages in JSP pages.
- Use redirects after successful form submissions to prevent accidental duplicate submissions.
- Keep the interface consistent across all modules.
- Test every feature before merging.

**Final objective:** Each member develops their assigned module independently while following the common entities, repositories, database schema, architecture and service contracts. The three modules must integrate into one working Carpool System.
