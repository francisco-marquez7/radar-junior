-- =====================================================================
-- V2 · Catálogo inicial de tecnologías y sus alias
-- Basado en las tecnologías que aparecen en el estudio de 26 ofertas
-- junior de Sevilla y remoto (oct–dic 2026), más las habituales del sector.
-- =====================================================================

INSERT INTO tecnologia (nombre, categoria) VALUES
    -- Lenguajes
    ('Java',           'LENGUAJE'),
    ('JavaScript',     'LENGUAJE'),
    ('TypeScript',     'LENGUAJE'),
    ('Python',         'LENGUAJE'),
    ('C#',             'LENGUAJE'),
    ('PHP',            'LENGUAJE'),
    ('Kotlin',         'LENGUAJE'),
    ('Go',             'LENGUAJE'),
    ('R',              'LENGUAJE'),
    ('SQL',            'LENGUAJE'),
    ('PL/SQL',         'LENGUAJE'),
    ('HTML',           'LENGUAJE'),
    ('CSS',            'LENGUAJE'),
    -- Frameworks
    ('Spring',         'FRAMEWORK'),
    ('Spring Boot',    'FRAMEWORK'),
    ('Hibernate',      'FRAMEWORK'),
    ('.NET',           'FRAMEWORK'),
    ('Angular',        'FRAMEWORK'),
    ('React',          'FRAMEWORK'),
    ('Vue',            'FRAMEWORK'),
    ('Node.js',        'FRAMEWORK'),
    ('Django',         'FRAMEWORK'),
    ('Laravel',        'FRAMEWORK'),
    ('React Native',   'FRAMEWORK'),
    -- Bases de datos
    ('PostgreSQL',     'BASE_DE_DATOS'),
    ('MySQL',          'BASE_DE_DATOS'),
    ('SQL Server',     'BASE_DE_DATOS'),
    ('Oracle',         'BASE_DE_DATOS'),
    ('MongoDB',        'BASE_DE_DATOS'),
    -- Nube y DevOps
    ('Git',            'NUBE_DEVOPS'),
    ('Docker',         'NUBE_DEVOPS'),
    ('Kubernetes',     'NUBE_DEVOPS'),
    ('AWS',            'NUBE_DEVOPS'),
    ('Azure',          'NUBE_DEVOPS'),
    ('GitHub Actions', 'NUBE_DEVOPS'),
    ('Jenkins',        'NUBE_DEVOPS'),
    ('Linux',          'NUBE_DEVOPS'),
    -- Testing
    ('JUnit',          'TESTING'),
    ('Mockito',        'TESTING'),
    ('Playwright',     'TESTING'),
    ('Selenium',       'TESTING'),
    ('Cypress',        'TESTING'),
    -- Plataformas de consultora
    ('SAP ABAP',       'PLATAFORMA'),
    ('Dynamics 365',   'PLATAFORMA'),
    ('Oracle APEX',    'PLATAFORMA'),
    ('Liferay',        'PLATAFORMA'),
    ('Drupal',         'PLATAFORMA'),
    ('UiPath',         'PLATAFORMA'),
    -- Herramientas
    ('Power BI',       'HERRAMIENTA'),
    ('Databricks',     'HERRAMIENTA'),
    ('n8n',            'HERRAMIENTA');

-- Cada tecnología es alias de sí misma, con su nombre normalizado:
-- minúsculas, sin espacios ni guiones.
INSERT INTO tecnologia_alias (alias, tecnologia_id)
SELECT regexp_replace(lower(nombre), '[[:space:]-]', '', 'g'), id
FROM tecnologia;

-- Alias adicionales: otras formas habituales de escribirlas en las ofertas.
INSERT INTO tecnologia_alias (alias, tecnologia_id)
SELECT a.alias, t.id
FROM (VALUES
    ('java17',            'Java'),
    ('java21',            'Java'),
    ('js',                'JavaScript'),
    ('ecmascript',        'JavaScript'),
    ('ts',                'TypeScript'),
    ('python3',           'Python'),
    ('csharp',            'C#'),
    ('golang',            'Go'),
    ('plsql',             'PL/SQL'),
    ('html5',             'HTML'),
    ('css3',              'CSS'),
    ('springframework',   'Spring'),
    ('springmvc',         'Spring'),
    ('springboot3',       'Spring Boot'),
    ('dotnet',            '.NET'),
    ('.netcore',          '.NET'),
    ('netcore',           '.NET'),
    ('.netframework',     '.NET'),
    ('asp.net',           '.NET'),
    ('asp.netcore',       '.NET'),
    ('react.js',          'React'),
    ('reactjs',           'React'),
    ('vue.js',            'Vue'),
    ('vuejs',             'Vue'),
    ('node',              'Node.js'),
    ('nodejs',            'Node.js'),
    ('postgres',          'PostgreSQL'),
    ('postgre',           'PostgreSQL'),
    ('mssql',             'SQL Server'),
    ('microsoftsqlserver','SQL Server'),
    ('oracledb',          'Oracle'),
    ('oracledatabase',    'Oracle'),
    ('mongo',             'MongoDB'),
    ('k8s',               'Kubernetes'),
    ('amazonwebservices', 'AWS'),
    ('microsoftazure',    'Azure'),
    ('junit5',            'JUnit'),
    ('abap',              'SAP ABAP'),
    ('dynamics',          'Dynamics 365'),
    ('dynamicscrm',       'Dynamics 365'),
    ('microsoftdynamics', 'Dynamics 365'),
    ('apex',              'Oracle APEX'),
    ('powerbi',           'Power BI')
) AS a (alias, nombre)
JOIN tecnologia t ON t.nombre = a.nombre
-- Por si un alias coincide con uno generado arriba a partir del nombre.
ON CONFLICT (alias) DO NOTHING;
