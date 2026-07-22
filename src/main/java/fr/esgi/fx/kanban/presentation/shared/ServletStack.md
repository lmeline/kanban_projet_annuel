# Servlet Stack

Custom servlet hierarchy on top of `HttpServlet` (Jakarta), factoring out session reading, the
`doXxx → handleXxx` routing, JSON (de)serialization and error handling. Two branches depending on the
response type: **JSON API** and **HTML** (Thymeleaf).

- `BaseServlet` — common base: `getConnectedUser`, `sessionStore`, path/query helpers.
- `BaseApiServlet` — REST API: `doGet/doPost/...` **final** delegate to `handleGet/handlePost/...`
  (overridden by concrete servlets); `parseBody`, `sendSuccess/sendError`, `handleException`.
- `BaseHtmlServlet` — HTML rendering: `render(template, model)`, `redirect`, Thymeleaf engine.

Upstream, a chain of **middlewares** (Jakarta `Filter`) handles auth, CSRF and guest routes, relying on
the same `SessionStore` as the servlets.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB

    class HttpServlet {
        <<external>>
    }
    class Filter {
        <<external>>
    }

    class BaseServlet {
        <<abstract>>
        #getConnectedUser(HttpServletRequest) UserReadModel
        #sessionStore(HttpServletRequest) SessionStore
        #pathString(HttpServletRequest, int) String
    }
    class BaseApiServlet {
        <<abstract>>
        #handleGet(...)
        #handlePost(...)
        #parseBody(HttpServletRequest, Class~T~) T
        #sendSuccess(...)
        #sendError(...)
        #handleException(HttpServletResponse, Exception)
    }
    class BaseHtmlServlet {
        <<abstract>>
        #render(req, resp, template, model)
        #redirect(resp, url)
    }

    class AddColumnServlet {
        <<...API servlets>>
    }
    class RootServlet
    class HomePageServlet

    class BaseMiddleware {
        <<abstract>>
        #isPublicRoute(HttpServletRequest) boolean
        #isGuestRoute(HttpServletRequest) boolean
    }
    class AuthMiddleware
    class CsrfMiddleware
    class GuestMiddleware

    class SessionStore {
        <<interface>>
    }
    class HttpSessionStore

    BaseServlet --|> HttpServlet
    BaseApiServlet --|> BaseServlet
    BaseHtmlServlet --|> BaseServlet
    AddColumnServlet --|> BaseApiServlet
    RootServlet --|> BaseHtmlServlet
    HomePageServlet --|> BaseHtmlServlet

    BaseMiddleware ..|> Filter
    AuthMiddleware --|> BaseMiddleware
    CsrfMiddleware --|> BaseMiddleware
    GuestMiddleware --|> BaseMiddleware

    HttpSessionStore ..|> SessionStore
    BaseServlet ..> SessionStore : reads
    BaseMiddleware ..> SessionStore : reads
```
