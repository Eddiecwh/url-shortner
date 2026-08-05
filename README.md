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

urls
|---|
id (PK)
original_url
short_code
expires_at (Maybe not needed, but custom expiration date would be a good feature)
created_dt
update_dt

Thinking about analytics and data measuring - it might make sense to track how many times a URL has been used.
We could implement just a simple row in URLs that increments a counter everytime a URL is clicked - but from a learning perspective, a seperate
visits table would help me to understand more about aggregate queries, time-based/custom filtering, JOIN patterns etc..

visits
|---|
id (PK)
url_id (FK)
clicked_at

API Endpoint Think-Through
From a user perspective - we would want to reveal two endpoints:
```
POST /urls           Submit a long URL and recieve a short URL
GET  /{shortcode}    Submit the shortURL as a path variable, and be redirected to the long URL destination
```

To Do List:
1. Expiry check in getUrlByShortCode
2. GET /urls/{id} — URL details
3. GET /urls/{id}/visits — visit history

4. Analytics endpoints (clicks per day, most popular)
5. Custom short codes
6. Redis caching

7. Spring Security + JWT
8. User ownership of URLs