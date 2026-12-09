# Proyecto final · Semana 3 · GitHub Copilot

**Alumno:** `Vicente Hernández Ramos` · **Usuario de GitHub:** `vicenhr`

## 1. Qué construí

| | Feature | Especificación |
|---|---|---|
| [x] | `PATCH /tasks/{id}/assignee` — cambiar el responsable | [`specs/assignee.md`](../specs/assignee.md) |

## 2. El pull request

- **URL del PR (mergeado):** `https://github.com/vicenhr/taskflow-copilot-vicenhr/pull/5>`
- **Commit del merge en `main`:** `da5d409 (HEAD -> main, origin/main, origin/HEAD) Merge pull request #5 from vicenhr/feature/assignee`
- **Comentarios de Copilot code review:** `2`

## 3. Cómo lo hice

| Paso | Qué hice | Evidencia |
|---|---|---|
| Rama y spec | `git switch -c feature/assignee` y copié la spec a `specs/` | `git log --oneline main..feature/assignee` (antes del merge) |
| Implementación | `copilot -p "/crear-endpoint-taskflow …"` con `gpt-6-luna` | `semana3/sesion-implementacion.md` (tiene la línea `Skill "crear-endpoint-taskflow" loaded successfully`) |
| Revisión | agente `revisor` sobre `semana3/proyecto-final.diff` | `semana3/revision.md` (termina con `Veredicto:`) |
| Tests | `mvn test` en verde | `92` |
| Comprobación REST | `verificar.ps1` con `casos-assignee.ps1` | sección 5 de este documento |
| Code review | Copilot en el PR | la pestaña *Files changed* del PR |

## 4. Qué hizo el agente y qué corregí yo

| # | Qué hizo mal el agente (archivo) | Quién lo detectó | Cómo quedó corregido |
|---|---|---|---|
| 1 | Hallazgo parcialmente falso: afirmó que no se cubrían `0` ni negativos, aunque `0` ya estaba probado (`src/test/java/com/taskflow/slice/ReasignarTareaControllerTest.java`). | Copilot code review en el PR; lo implementó Copilot CLI. | Copilot CLI añadió el test parametrizado para `0` y `-1`, comprobando 400, el detalle `assigneeId` y que no se invoque la reasignación. Evidencia: `semana3/code-review.md` y `semana3/correccion-revision.md`; quedó en el commit de merge `da5d409` (PR #5). |

**Lo que el agente hizo bien a la primera** (una o dos líneas): `Agregar los cambios pertinentes a todo el src excepto por algunas mejoras que copilot review recomendo.`

## 5. Comprobaciones REST

```text
Repositorio: C:\Users\vicen\taskflow-copilot-vicenhr
URL de la app: http://127.0.0.1:8080
Empaquetando con Maven (mvn -q package -DskipTests), tarda unos segundos...
App arrancando (PID 18612). Esperando a que /info responda...
App lista en 14 s.
[OK]    GET /tasks/overdue devuelve solo la tarea 7
[OK]    GET /tasks/unassigned devuelve las tareas 4 y 6
[OK]    GET /projects/1/summary
[OK]    GET /projects/2/summary
[OK]    GET /projects/3/summary
[OK]    GET /projects/99/summary responde 404
[OK]    GET /projects/1/summary sin token responde 401
[OK]    PATCH /tasks/4/assignee asigna a luis
[OK]    GET /tasks/4 conserva el responsable nuevo
[OK]    PATCH /tasks/4/status a DONE ahora responde 200
[OK]    PATCH /tasks/2/assignee (DONE) responde 422
[OK]    PATCH /tasks/99/assignee responde 404
[OK]    PATCH /tasks/6/assignee con {} responde 400 y nombra assigneeId
[OK]    PATCH /tasks/6/assignee con 0 responde 400
[OK]    PATCH /tasks/6/assignee sin token responde 401
App detenida (PID 18612).
[OK]    App apagada: el puerto 8080 ya no responde
RESULTADO: 16/16 OK
```

## 6. Créditos de la semana

| Qué | AI credits |
|---|---|
| Usados en diciembre según github.com (incluye semanas anteriores si usaste Copilot antes) | `281` |
| Implementación con la skill (`AI Credits` del PF-2) | `0.57` |
| Revisión del `revisor` (`AI Credits` del PF-3) | `0.44` |
| Correcciones del PF-4 y del PF-6, si hubo (`AI Credits`) | `2` |
