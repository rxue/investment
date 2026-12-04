# Yahoo Finance API
Yahoo Finance API is an *upstream provider* for fetching financial data such as stock prices, and relevant metrics etc.

## Mechanism
### Request to endpoint https://query2.finance.yahoo.com/v10/finance/quoteSummary/
Request to the *Quote Summary* needs the cookie and *crumb*
1. get *cookie* by sending request to http://fc.yahoo.com
2. get *crumb* by sending request with the retrieved cookie to http://https://query2.finance.yahoo.com/v1/test/getcrumb
3. after getting both, use the same http client with the same cookie to send request with the cookie and *crumb*



