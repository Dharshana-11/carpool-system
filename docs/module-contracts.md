# Carpool System — Module Contracts

## Shared architecture

Spring Boot + Spring MVC + JSP + Spring Data JPA + Hibernate + MySQL.

Application flow:

JSP → Controller → Service → Repository → Entity → MySQL

## Module ownership

### Member 1 — Authentication and Driver

- UserService
- VehicleService
- RideService
- Authentication and driver controllers
- Auth and driver JSP pages

### Member 2 — Ride Search

- RideSearchService
- Ride search controller
- Ride search DTOs
- Ride search JSP pages

### Member 3 — Bookings

- BookingService
- PaymentService
- ReviewService
- Booking, payment and review controllers
- Booking DTOs
- Booking JSP pages

## Shared entities and repositories

Use the existing seven entity classes and repositories:
User, Vehicle, Ride, RideStop, Booking, Payment and Review.

Do not create duplicate entities or tables.

## Important service contracts

**UserService**

- register(RegisterRequest request)
- getUserProfile(Long userId)

**VehicleService**

- addVehicle(Long ownerId, VehicleRequest request)
- getVehiclesByOwner(Long ownerId)
- updateVehicle(Long vehicleId, VehicleRequest request)

**RideService**

- publishRide(Long driverId, RideCreateRequest request)
- updateRide(Long rideId, Long driverId, RideCreateRequest request)
- cancelRide(Long rideId, Long driverId)
- getRidesByDriver(Long driverId)

**RideSearchService**

- searchRides(RideSearchRequest request)
- getRideDetails(Long rideId)

**BookingService**

- createBooking(Long passengerId, BookingCreateRequest request)
- getBookingsByPassenger(Long passengerId)
- getBookingsForDriver(Long driverId)
- confirmBooking(Long bookingId, Long driverId)
- rejectBooking(Long bookingId, Long driverId)
- cancelBooking(Long bookingId, Long passengerId)

**PaymentService**

- processSimulatedPayment(Long bookingId, Long passengerId, String paymentMethod)
- getPaymentByBooking(Long bookingId)

**ReviewService**

- submitReview(Long reviewerId, ReviewCreateRequest request)
- getReviewsForUser(Long userId)

## Integration rules

- A user can act as both driver and passenger.
- The authenticated user's ID comes from the session/security context.
- Member 2 uses the shared Ride entity and repositories.
- Member 2 sends booking creation requests to Member 3's BookingController.
- Booking status and seat availability updates must be transactional.
- Only the ride's driver can accept or reject booking requests.
- Reviews are allowed only between participants after ride completion.
- Use DTOs for form data and responses rather than exposing entities directly.
- Shared entity or repository changes must be discussed before implementation.

## Main URL ownership

Member 1:

- /register
- /login
- /logout
- /driver/\*\*

Member 2:

- /rides
- /rides/search
- /rides/{id}

Member 3:

- POST /bookings
- /bookings/\*\*
- /payments/\*\*
- /reviews

All members work on separate feature branches and merge through pull requests.
