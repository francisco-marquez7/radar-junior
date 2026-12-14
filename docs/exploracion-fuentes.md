# Exploración de fuentes de ofertas: InfoJobs y Adzuna

Fecha: 2026-12-14.

> **Estado: exploración incompleta.** Los puntos 1 y 4 (documentación y condiciones de uso) están
> hechos leyendo las páginas oficiales. Los puntos 2 y 3 (búsquedas reales con curl, totales, muestras
> de 10 ofertas, comprobación de URLs, descripciones y duplicados) **no se han podido hacer**: en el
> proyecto no existe el fichero `.env` (solo `.env.example`, que no contiene claves de InfoJobs ni de
> Adzuna) y tampoco hay variables de entorno con esos nombres. Sin credenciales las dos APIs
> rechazan las peticiones (comprobado: InfoJobs devuelve 401 y Adzuna 400 sin claves).
> Lo marcado como «no verificado» sale solo de la documentación, no de respuestas reales.

## 1. InfoJobs

Fuente: <https://developer.infojobs.net> (operación `GET /offer`, `GET /offer/{offerId}`, guía de
autenticación de la app).

### Autenticación
- Hay que registrar una aplicación en el developer site (con una cuenta de InfoJobs) para obtener
  *Client ID* y *Client secret*.
- Todas las llamadas llevan HTTP Basic (`Authorization: Basic base64(clientId:clientSecret)`).
  Las operaciones de búsqueda tienen rol «public», sin OAuth de usuario.
- Base: `https://api.infojobs.net/api/9/offer` (búsqueda) y `/api/9/offer/{id}` (detalle).

### Búsqueda: filtros disponibles
| Necesidad | Parámetro | Notas |
| --- | --- | --- |
| Palabra clave | `q` | p. ej. `q=java` |
| Provincia Sevilla | `province=sevilla` o `provinceIds=<id>` | los valores salen de `/dictionary/province` |
| Categoría informática | `category=` / `subcategory=` | valores de `/dictionary/category` y `/dictionary/subcategory` (no verificado el slug exacto de informática) |
| Experiencia | `experienceMin=` | **filtro estructurado**: `no-requerida`, `al-menos-1-anos`, `al-menos-3-ano`… Con varios valores actúa como rango (ej.: de «no requerida» a «al menos 3 años») |
| Teletrabajo | `teleworking=` | `solo-teletrabajo`, `teletrabajo-posible`… (valores de `/dictionary/teleworking`) |
| País | `country=espana` o `countryIds=` | |
| Fecha | `sinceDate=` | `_24_HOURS`, `_7_DAYS`, `_15_DAYS`, `ANY` |
| Paginación | `page`, `maxResults` | recomiendan ≤ 50 por página (por defecto 20) |

Es decir, la propia API permite el filtro que se busca: provincia + categoría + `experienceMin`
hasta 3 años + `teleworking`.

### Respuesta (según documentación; no verificado con datos reales)
- Total de resultados: campo `totalResults` (más `totalPages`, `currentPage`, `pageSize`).
- Por oferta en el listado: `id`, `title`, `link`, `city`, `province`, `author` (empresa: `name`,
  `id`, `uri`), `published`, `updated`, `salaryMin/Max/Period`, `contractType`, `workDay`, `study`,
  **`experienceMin`** (campo estructurado), **`teleworking`** (campo estructurado),
  `requirementMin` (hasta 2500 caracteres, recortado), `applications`.
- Detalle (`/offer/{id}`): además `description` («the job offer full description»), `experienceMin`,
  requisitos mínimos y deseados.
- Modalidad: viene en `teleworking` (presencial/remoto/mixto según el diccionario), no hay un campo
  «híbrido» separado; habrá que ver los valores reales de `/dictionary/teleworking`.
- Experiencia: **campo estructurado** (`experienceMin`), además del texto.
- URL: `link` = «URL of the offer published at Infojobs portal». Es la oferta original en InfoJobs,
  donde el candidato se inscribe (no verificado con una llamada real).
- Descripción: en el listado solo `requirementMin` (recortado); la descripción completa exige una
  segunda llamada por oferta al detalle (más peticiones).
- Límites de uso: la documentación pública no indica peticiones por minuto. Las condiciones solo
  mencionan el umbral comercial de **250.000 llamadas diarias** (ver sección 3).

## 2. Adzuna

Fuente: <https://developer.adzuna.com> (Overview, Search ads, Terms of Service). La referencia
interactiva (`/activedocs`) se renderiza dinámicamente y no se pudo leer con curl, así que la lista
completa de parámetros **no está verificada**.

### Autenticación
- Registro gratuito en el portal para obtener `app_id` y `app_key`; se pasan **como parámetros de la
  URL** en cada llamada.
- Base: `https://api.adzuna.com/v1/api/jobs/{pais}/search/{pagina}?app_id=…&app_key=…`.
- El código de país para España es `es` (según fuentes de terceros; no confirmado por la
  documentación oficial leída).

### Búsqueda: filtros
- Documentados en la página oficial: `what` (palabras), `what_exclude`, `where` (ubicación),
  `results_per_page`, `sort_by`, `salary_min`, `full_time`, `permanent`, `content-type`.
- Categoría: la respuesta trae `category` con `tag` (ej. `it-jobs`); existe endpoint `categories`.
  Filtrar por categoría con `category=` es lo habitual en la API, pero no está en las páginas
  leídas (no verificado).
- **Experiencia:** no aparece ningún filtro ni campo de experiencia en la documentación leída.
  Habría que filtrar por texto (`what`/`what_exclude`) o analizar la descripción.
- **Teletrabajo:** no aparece ningún filtro estructurado en la documentación leída; habría que
  buscarlo por palabra clave («remoto», «teletrabajo»).

### Respuesta (según los ejemplos de la documentación; no verificado)
- Campos: `id`, `title`, `company.display_name`, `location.display_name` y `location.area`,
  `created`, `category`, `salary_min/max`, `contract_type`, `contract_time`, `redirect_url`,
  `description`, y el total de resultados (`count`) en la raíz.
- Descripción: la documentación dice literalmente «we currently only provide a snipped of the job
  description in the response» → **siempre recortada**.
- URL: `redirect_url` apunta a un enlace de Adzuna (`…/jobs/land/ad/<id>…`) que redirige a la oferta.
  Si lleva a la oferta original o a una página intermedia de Adzuna no está verificado.
- Límites de uso: la página de condiciones dice que los límites «are shown in your account» y que
  Adzuna «may vary limits from time to time». No hay cifras públicas en las páginas oficiales.
- Duplicados con InfoJobs: no comprobado (requiere ejecutar las búsquedas).

## 3. Condiciones de uso

### 3.1 InfoJobs
Texto oficial «Condiciones de uso de la API de InfoJobs» (fechado **noviembre 2012**), en
<https://developer.infojobs.net/legal/legal/terms-of-use.xhtml> (es el enlace «Condiciones de uso»
del pie del developer site).

**Guardar ofertas**
- «Puedes almacenar en la memoria caché los datos que recibas a través del uso de la API de InfoJobs
  con objeto de mejorar la experiencia de los candidatos de la aplicación, pero debes procurar
  mantener dichos datos actualizados. Este permiso no te concede ningún derecho sobre los datos.»
- «Nunca serás propietario de los datos de InfoJobs.»
- «Si dejas de utilizar la plataforma o desactivamos tu aplicación, deberás eliminar todos los datos
  que hayas recibido mediante el uso de la API de InfoJobs» (con excepciones para datos básicos de
  cuenta o consentimiento del usuario).
- Sección 3.5 (uso comercial, requiere programa de Partners y acuerdo): «Aplicaciones que desean
  almacenar o exportar datos de InfoJobs (usos prohibidos explicados en Sección 3.3)».
- *Ambigüedad:* la caché está permitida «para mejorar la experiencia», pero guardar ofertas en una
  base de datos propia se parece a «almacenar … datos de InfoJobs», que exige acuerdo de Partners.
  No define dónde acaba una cosa y empieza la otra.

**Mostrarlas en otra web / agregadores**
- Usos prohibidos (3.3): «Aplicaciones que sean agregadores de ofertas.»
- Código de conducta (1.1): «Usar los contenidos o datos de InfoJobs para crear otro portal de empleo.»
- «Aplicaciones que compitan con el modelo de negocio, servicios y prestaciones de InfoJobs.»
- «La función principal de tu aplicación en InfoJobs […] no puede ser sacar a los candidatos de
  InfoJobs y conducirlos a otro sitio web.»
- «No venderás ni cederás ningún dato a ningún tercero.»
- Conclusión directa del texto: un portal de ofertas que reúna ofertas de InfoJobs choca con estas
  prohibiciones. Lo que no queda claro es si un portal que enlaza a la oferta original cuenta como
  «agregador»; la letra no lo salva.

**Citar la fuente / enlazar**
- «Debes especificar claramente que InfoJobs no es el proveedor de este contenido y que no es
  responsable en ningún momento de las posibles infracciones que de él se deriven.»
- No hay una obligación explícita de enlazar a la oferta original. Sí hay normas de marca: no usar
  «InfoJobs» en el nombre salvo con la fórmula «para InfoJobs» y no usar su logo como elemento más
  destacado.

**Uso no comercial**
- No hay una cláusula de «uso personal o no comercial» permitido. Sección 3.5: requieren acuerdo de
  Partners las apps que «vendan publicación de ofertas», las que superen «250.000 llamadas diarias»
  o 50.000 usuarios/mes en login, y las que quieran «almacenar o exportar datos de InfoJobs».
  Un proyecto personal sin ingresos no encaja en esa lista salvo por el almacenamiento: ambiguo.

**Otras notas**
- El texto es de 2012 y está pensado para apps de candidatos; algunas cláusulas (marca, datos de
  usuario, OAuth) no se adaptan a un portal de ofertas, lo que añade incertidumbre.
- «InfoJobs se reserva el derecho de servir publicidad a través de su API (por ejemplo: ofertas
  destacadas).»

### 3.2 Adzuna
Texto oficial: <https://developer.adzuna.com/docs/terms_of_service>.

**Guardar ofertas**
- No hay ninguna cláusula que permita o prohíba guardar ofertas. Ambiguo.
- Al terminar: «Upon termination of this agreement, for any reason and by either party, an API user
  shall immediately remove all insertion codes and data acquired from Adzuna from all pages of its
  web sites.» (borrado obligatorio, lo que sugiere que los datos no son del usuario).
- «Any use, including commercial analysis, resale of data […] requires our written agreement.»

**Mostrarlas en otra web**
- Uso permitido: «Publishing Adzuna ad listings». Además: «Adzuna API users are encouraged to
  publish Adzuna listings […] provided they comply with the following attribution requirements».
- Es la fuente cuyo uso expreso es publicar los anuncios en otra web, a diferencia de InfoJobs.

**Citar la fuente / enlazar**
- «An API user shall label each displayed advert with the phrase "Adzuna" at least 116 X 23 pixels in
  size, wherein the word "Adzuna" shall be hyperlinked to http://www.adzuna.co.uk or the relevant
  local domain».
- Obligatoria la atribución por cada anuncio mostrado. No obliga a enlazar a la oferta original, pero
  el enlace natural es `redirect_url`.

**Uso comercial / no comercial**
- «The free tier is intended for evaluating the API.»
- «Any use of the Adzuna API by a commercial, government or academic organisation […] is permitted
  subject to a 14 day trial period.»
- «After the trial period ends, and for any use in a product or service that generates revenue or
  leads, a licence agreement is required.»
- «Any other use, including commercial analysis, resale of data, and sales prospecting or lead
  generation, requires our written agreement.»
- Ambiguo: no define si un proyecto personal/portfolio gratuito cae en «Personal job search» o
  «Publishing Adzuna ad listings» (permitidos) o en «uso comercial».

**Otras restricciones relevantes**
- «An API user agrees to direct all queries via Adzuna. Any attempt to contact a third party, even
  where they provide listings content, will be considered a breach of these terms and conditions.»
  Es decir, no se puede ir a la fuente original (p. ej. InfoJobs) a pedir los datos por otra vía.
- «Adzuna has absolute discretion over granting access to users.» y «Adzuna reserves the right to
  change the Terms of Service at any time.»
- Límites: no hay cifras públicas; «shown in your account».

## 4. Qué falta por hacer (necesita las claves)
1. Crear `.env` con `INFOJOBS_CLIENT_ID`, `INFOJOBS_CLIENT_SECRET`, `ADZUNA_APP_ID`, `ADZUNA_APP_KEY`
   (o los nombres que prefieras) y repetir la exploración.
2. InfoJobs: consultar `/dictionary/province`, `/dictionary/category`, `/dictionary/teleworking` y
   `/dictionary/experience-min`; lanzar Sevilla y remoto con `experienceMin` ≤ 3 años; comprobar
   `totalResults`, muestra de 10, `link` y longitud de `description` en el detalle.
3. Adzuna: probar país `es`, `category=it-jobs`, `where=sevilla` y búsqueda de remoto; ver si
   `redirect_url` acaba en la oferta original y si aparecen anuncios de InfoJobs (duplicados).
4. Mirar en la cuenta de Adzuna los límites reales del plan.

## 5. Conclusión (provisional, sin pruebas con datos reales)
1. **InfoJobs** tiene los mejores filtros (provincia, `experienceMin`, `teleworking` y `link` a la oferta original), pero sus condiciones prohíben agregadores y «crear otro portal de empleo» y exigen acuerdo de Partners para almacenar datos: no sirve como fuente de un portal sin ese acuerdo.
2. **Adzuna** permite expresamente publicar sus anuncios en otra web, con su marca enlazada en cada uno; pero no ofrece filtros de experiencia ni de remoto (a confirmar), y la descripción llega recortada.
3. Cualquier uso en un producto «que genere ingresos o leads» en Adzuna, y el almacenamiento masivo en InfoJobs, requieren acuerdo escrito: para un proyecto de portfolio sin ingresos queda ambiguo y conviene preguntarles.
4. Los límites de peticiones no son públicos en ninguna de las dos; habría que consultarlos en las cuentas.
5. Recomendación: probar primero Adzuna para el portal (con atribución y sin caché larga) y usar InfoJobs solo si se firma el acuerdo; confirmar con las claves reales la calidad de datos (experiencia, remoto, URL) antes de decidir.
