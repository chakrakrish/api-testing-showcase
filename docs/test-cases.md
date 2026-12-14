# Test cases

Both suites use the same IDs, so a failure in either points to the same written case.

| ID | Case | Postman | REST Assured |
| --- | --- | --- | --- |
| API-U01 | Registering returns a token and the profile sent; body matches the schema | ✓ | ✓ |
| API-U03 | Valid credentials log in and return a token | ✓ | ✓ |
| API-U04 | A wrong password is refused | ✓ | ✓ |
| API-U05 | The current-user endpoint returns 401 without a valid token | ✓ | ✓ |
| API-U06 | The current-user endpoint returns the signed-in user | ✓ | (in U05) |
| API-A01 | A created article stores every field, tags and author | ✓ | ✓ |
| API-A02 | Creating an article without a token returns 401 | ✓ | ✓ |
| API-A03 | Empty required fields return 422 | title | title, description, body |
| API-A04 | Reading the article returns the same slug | ✓ | |
| API-A05 | The author can update the article | ✓ | ✓ |
| API-A06 | Listing by author returns only that author's articles | ✓ | |
| API-A07 | The author can delete the article | ✓ | ✓ |
| API-A08 | A deleted article returns 404 | ✓ | ✓ |
| API-A09 | Another user cannot update or delete the article (401/403, or 404 on the isolated demo), and the article stays unchanged | | ✓ |
| API-C01 | A comment is added | ✓ | |
| API-C02 | The new comment is listed | ✓ | |
| API-C03 | The comment can be deleted | ✓ | |

**Not covered:** a duplicate email (API-U02). The hosted demo isolates every account, so the same email can register twice there; the case only makes sense on a shared backend.

Every response must also arrive within `maxResponseMs` (5,000 ms by default) in the Postman suite.
