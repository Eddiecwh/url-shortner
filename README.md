# url-shortner
Developing a URL shortner to learn how backend systems are built

Some pre-development thoughts:
What are some interesting problems I might face building this?
- How do I handle mutating various domain names into a concise format
- How do I handle URL that redirect themselves?
- What would happen if someone tried to shorten a URL that's already sortened? (double feed)
- Would there be a case where two shortened URLs are the same?
- How would I deal with collisions? if generated URLs are the same?
- How would I handle requests after a very large number?
    - Would there be a limit to requests I can process?

Data Model Think-Through
Let's say we turn a URL into our shortened URL - `shortner.com/ae1234`, we need to store the short code

| urls                                                                              |
|-----------------------------------------------------------------------------------|
| id (PK)                                                                           |
| original_url                                                                      |
| short_code                                                                        |
| expires_at (Maybe not needed, but custom expiration date would be a good feature) |
| created_dt                                                                        |
| update_dt                                                                         |

Thinking about analytics and data measuring - it might make sense to track how many times a URL has been used.
We could implement just a simple row in URLs that increments a counter everytime a URL is clicked - but from a learning perspective, a seperate
visits table would help me to understand more about aggregate queries, time-based/custom filtering, JOIN patterns etc..

| visits       |
|--------------|
| id (PK)      |
| url_id (FK)  |
| clicked_at   |

API Endpoint Think-Through
From a user perspective - we would want to reveal two endpoints:

```
POST /urls           Submit a long URL and recieve a short URL
GET  /{shortcode}    Submit the shortURL as a path variable, and be redirected to the long URL destination
```

To Do List:
1. Expiry check in getUrlByShortCode (done)
2. GET /urls/{id} — URL details (done)
3. GET /urls/{id}/visits — visit history (done)

4. Analytics endpoints (clicks per day, most popular) (done)
5. Custom short codes (done)
6. Redis caching

7. Spring Security + JWT
8. User ownership of URLs

<hr>

***Expiry Check***:

When a user visits a link that is expired, should we:
- Throw an exception, return 410/404 error to the user
- automatically regenerate a new shortcode and redirect it

Automatically regenerating a new short code seems better for user experience. If a user is using the url-shortner, they probably don't care about
the logistics of the application. They just want to be redirected.

But let's say someone shares the shortCode on social media and 1000 people click it. When the code expires, our system regenerates a new code
but all 1000 people that bookmarked the old link still have an expired code.

What if we have logic that keeps popular URLs active for longer? Currently we have it
set to expire a week from creation, but what if every time it is clicked, the expiration date is increased by 2 hours?
Essentially becomes like a TTL that resets on activity.

```
1. Find URL by short code → throw if not found
2. If expired → throw 410 Gone (truly dead, no recent activity)
3. If not expired → extend expiresAt by 7 days → save → redirect
```

<hr>

***GET /urls/{id} — URL details (Management Endpoint)***
- Done

***GET /urls/{id}/visits — Visit details (Management Endpoint)***
- Done

<hr>

***Analytics endpoints (clicks per day, most popular)***
For clicks per day: I am wondering how'd i'd display this information - should we take an id as a variable, and return the count of clicks per day? 
What does per day mean only today, or for the past week? should these be parameters?

Thinking about it logically, a useful breakdown might be like:
```
2026-08-01 -> 5 clicks
2026-08-02 -> 6 clicks
2026-08-03 -> 2 clicks
```
So maybe we pass the date range as a parameter, and we return the number of clicks
for everyday, starting from that day until the supplied end date

```commandline
GET /urls/{urlId}/analytics?startDate=2026-08-01&endDate=2026-08-03
```

We'll have to think about some fallbacks too, 
for example:
- if no date range is supplied?
  - Supply the last week (default)
- How do we handle end date/start date > today
  - Start date > today (throw error)
  - endDate > today (if startDate is < today, just return date range until today)

I want to introduce another endpoint
```
GET /urls/analytics/mostVisited
Optional parameters:
- startDate
- endDate
- limit (top x results)
```
It will have optional parameters startDate and endDate and will return a list of the top x most visited sites.
Only 1 controller endpoint will be defined, but will point to a service method that redirects to 2 different repo
methods, one with date params and one without. This will help me to practice some custom JPQL queries.

Some interesting finds:
With our previous VisitHistoryDTO, we are passing in startDate and endDate of `LocalDate` types, and because we are mapping the JPQL
query response into our custom DTO it is having issues converting Visits.clickedDt as LocalDate since that is an explicit property
of the VisitHistoryDTO

```
@Query("SELECT new com.eddiecwh.url_shortner.dto.VisitHistoryDTO(CAST(v.clickedDt AS date), COUNT(v.id)) " +
            "FROM Visits v " +
            "WHERE v.url.id = :urlId " +
            "AND CAST(v.clickedDt AS date) BETWEEN :startDate AND :endDate " +
            "GROUP BY CAST(v.clickedDt AS date) " +
            "ORDER BY CAST(v.clickedDt AS date)")
```

I had previously setup my DTO to just use the `@allargsconstructor`, but ran into errors - with the solution being to explicitly
define the constructor and manually type cast the date parameter into sql's expected date object

```
@Data
public class VisitHistoryDTO {
    LocalDate date;
    Long visits;

    public VisitHistoryDTO(Object date, Long visits) {
        this.date = ((java.sql.Date) date).toLocalDate();
        this.visits = visits;
    }
}
```

<hr>

***Custom Short Codes***

Think this might be a tricky one, currently our request body takes an original URL and encodes it with our custom
base64 encoder file - we'll have to modify this DTO to accept a parameter for an optional shortCode like:

```commandline
{
    "originalUrl" : "https://www.google.com"
    "customShortCode" : "eddiesLink"
}
```

Thinking about how this will have to play with our current validations like:
- (Checking if a shortCode already exists)
  - Will this custom shortCode tell a user a shortCode already exists? or is this private to a user that generates it?
- On the logistical side of the house:
  - What if this custom shortCode already exists?
    - Maybe we just throw a custom "shortCodeInUseException"
  - What characters should be allowed?
    - I think for simplicity's sake we limit it to alphanumeric characters (a-zA-Z0-9), no special characters
  - Should there be a length limit?
    - I would think a 6-character limit seems reasonable

Some other concerns:
- Should a custom shortCode have its own column in the URL entity? 
  - I'm just thinking of a situation where let's say "eddie" is the supplied shortCode and "eddie" somehow already exists
    as a non-custom shortCode - would the two conflict?
    - Talking it through with Claude, I think we'd just throw our custom "shortCodeInUseException" - so no real need for us
      to have a separate column in our URL entity

Proposed workflow:
```
customCode supplied -> validate format -> check if taken -> save with custom code
customCode = null   -> default behavior (base62 encoding)
```

I've also introduced a few more exceptions for this improved workflow:
`InvalidCustomCodeException` returns 400 Bad Request
`ShortCodeInUseException`    returns 409 Conflict

Which all bubble up to the GlobalException handler to ensure that the correct status codes
are returned instead of a generic 500 server error, which is not indicative of what the actual problem was

<hr>

***Redis Caching***
