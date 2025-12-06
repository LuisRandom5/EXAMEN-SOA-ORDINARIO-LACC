# soap_server.py
# Necesita: pip install spyne mysql-connector-python werkzeug

import logging
import os
from datetime import datetime

from spyne import Application, rpc, ServiceBase, Iterable, Integer, Unicode, ComplexModel, String
from spyne.protocol.soap import Soap11
from spyne.server.wsgi import WsgiApplication
from werkzeug.serving import run_simple
from werkzeug.wrappers import Request, Response
import mysql.connector

# --- Configuración de Logging ---
logging.basicConfig(level=logging.INFO)
logging.getLogger('spyne.protocol.xml').setLevel(logging.INFO)

# --- Configuración de la Base de Datos ---
# Lee las credenciales de variables de entorno. Ideal para producción (p.ej. Railway).
# Los valores después de ':' son por defecto, para desarrollo local.
DB_CONFIG = {
    'host': os.environ.get('DB_HOST', 'localhost'),
    'port': int(os.environ.get('DB_PORT', 3306)),
    'database': os.environ.get('DB_DATABASE', 'uav_integracion'),
    'user': os.environ.get('DB_USER', 'tu_usuario'),
    'password': os.environ.get('DB_PASSWORD', 'tu_contraseña')
}

def get_db_connection():
    """Crea y retorna una conexión a la base de datos."""
    try:
        logging.info(f"Conectando a la BD en {DB_CONFIG['host']}:{DB_CONFIG['port']}...")
        conn = mysql.connector.connect(**DB_CONFIG)
        return conn
    except mysql.connector.Error as err:
        logging.error(f"Error de conexión a la BD: {err}")
        return None

# --- Definición del Modelo de Datos para Spyne ---
class Alumno(ComplexModel):
    __namespace__ = 'uav.alumnos'
    id = Integer
    nombre = Unicode(30)
    matricula = Unicode(30)
    carrera = Unicode(50)

# --- Definición del Servicio SOAP ---
class ServicioMatricula(ServiceBase):
    @rpc(Unicode(30), Unicode(30), Unicode(50), _returns=Alumno)
    def registrar_alumno(ctx, nombre, matricula, carrera):
        """
        Registra un nuevo alumno en la base de datos.
        Devuelve el objeto Alumno creado.
        """
        conn = get_db_connection()
        if not conn:
            raise Exception("No se pudo conectar a la base de datos.")
        
        cursor = conn.cursor(dictionary=True)
        try:
            # Verificar si la matrícula ya existe
            cursor.execute("SELECT * FROM alumnos WHERE matricula = %s", (matricula,))
            if cursor.fetchone():
                raise ValueError(f"La matrícula '{matricula}' ya existe.")

            # Insertar nuevo alumno
            query = "INSERT INTO alumnos (nombre, matricula, carrera) VALUES (%s, %s, %s)"
            cursor.execute(query, (nombre, matricula, carrera))
            conn.commit()
            
            new_id = cursor.lastrowid
            logging.info(f"Alumno registrado con ID: {new_id}")

            # Devolver el objeto creado
            return Alumno(id=new_id, nombre=nombre, matricula=matricula, carrera=carrera)

        except Exception as e:
            logging.error(f"Error en registrar_alumno: {e}")
            conn.rollback()
            raise e
        finally:
            cursor.close()
            conn.close()

    @rpc(Iterable(String), _returns=Integer)
    def eliminar_alumnos(ctx, matriculas):
        """
        Elimina alumnos basados en una lista de matrículas.
        Lógica: Primero consulta si existen, luego los elimina.
        Devuelve el número de alumnos eliminados.
        """
        conn = get_db_connection()
        if not conn:
            raise Exception("No se pudo conectar a la base de datos.")
            
        cursor = conn.cursor()
        matriculas_a_eliminar = []
        
        try:
            # 1. Consultar qué matrículas de la lista existen
            # Creamos un placeholder %s por cada matrícula en la lista
            placeholders = ','.join(['%s'] * len(matriculas))
            query_existencia = f"SELECT matricula FROM alumnos WHERE matricula IN ({placeholders})"
            
            cursor.execute(query_existencia, tuple(matriculas))
            
            for row in cursor.fetchall():
                matriculas_a_eliminar.append(row[0])

            if not matriculas_a_eliminar:
                logging.info("Ninguna de las matrículas proporcionadas existe.")
                return 0

            # 2. Eliminar solo las matrículas que existen
            placeholders_eliminar = ','.join(['%s'] * len(matriculas_a_eliminar))
            query_eliminar = f"DELETE FROM alumnos WHERE matricula IN ({placeholders_eliminar})"
            
            cursor.execute(query_eliminar, tuple(matriculas_a_eliminar))
            conn.commit()
            
            eliminados_count = cursor.rowcount
            logging.info(f"Se eliminaron {eliminados_count} alumnos.")
            
            return eliminados_count

        except Exception as e:
            logging.error(f"Error en eliminar_alumnos: {e}")
            conn.rollback()
            raise e
        finally:
            cursor.close()
            conn.close()


# --- Middleware para manejar CORS ---
class CorsMiddleware:
    def __init__(self, app):
        self.app = app

    def __call__(self, environ, start_response):
        # Manejar la solicitud pre-vuelo (preflight) de CORS
        if environ['REQUEST_METHOD'] == 'OPTIONS':
            headers = [
                ('Access-Control-Allow-Origin', '*'),
                ('Access-Control-Allow-Methods', 'POST, OPTIONS'),
                ('Access-Control-Allow-Headers', 'Content-Type, SOAPAction'),
            ]
            start_response('204 No Content', headers)
            return []

        # Para la solicitud POST principal, añadimos el header a la respuesta
        def custom_start_response(status, headers, exc_info=None):
            headers.append(('Access-Control-Allow-Origin', '*'))
            return start_response(status, headers, exc_info)

        return self.app(environ, custom_start_response)

# --- Creación de la Aplicación Spyne y el Servidor WSGI ---
application = Application([ServicioMatricula],
    tns='uav.alumnos.soap',
    in_protocol=Soap11(validator='lxml'),
    out_protocol=Soap11()
)

# Envolvemos la aplicación WSGI de Spyne con nuestro middleware de CORS
wsgi_app = WsgiApplication(application)
cors_app = CorsMiddleware(wsgi_app)

if __name__ == '__main__':
    host = '127.0.0.1'
    port = 7789
    logging.info(f"Servidor SOAP escuchando en http://{host}:{port}")
    logging.info(f"WSDL disponible en http://{host}:{port}/?wsdl")
    
    run_simple(host, port, cors_app)
