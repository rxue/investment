# Yahoo Finance API
Yahoo Finance API is an *upstream provider* for fetching financial data such as stock prices, and relevant metrics etc.

## Mechanism
### Request to endpoint https://query2.finance.yahoo.com/v10/finance/quoteSummary/
Request to the *Quote Summary* needs the cookie and *crumb*
#### 1. get *cookie* by sending request to http://fc.yahoo.com
sample response data
```
A3=d=AQABBMCQEmsCEKlhPRZh9YeK81JltdWsjvMFEgEBAQHiE2sca_S_ccAB_eMDAA&S=AQAAApJgoZlwM3niJ1SqrWwAvnc; Expires=Sat, 4 Dec 2027 16:06:56 GMT; Max-Age=31557600; Domain=.yahoo.com; Path=/; SameSite=None; Secure; HttpOnly
```
* `A3` - name of the cookie
* `d` - the browser identifier
* `S` - *signature* (given by Yahoo) or *MAC* over `d`. It is used to confirm that `d` was issued by Yahoo, and it has to match a corresponding *crumb*

2. get *crumb* by sending request with the retrieved cookie to http://https://query2.finance.yahoo.com/v1/test/getcrumb
3. after getting both, use the same http client with the same cookie to send request with the cookie and *crumb*



