
DROP TABLE IF EXISTS public.abono_comision;
DROP TABLE IF EXISTS public.comision_formato;
DROP TABLE IF EXISTS public.referencia_comision;
DROP TABLE IF EXISTS public.animacion;
DROP TABLE IF EXISTS public.ilustracion;
DROP TABLE IF EXISTS public.cliente_red_social;
DROP TABLE IF EXISTS public.comision_clasificacion;
DROP TABLE IF EXISTS public.alt_comision;
DROP TABLE IF EXISTS public.comision;

DROP TABLE IF EXISTS public.formato_archivo;
DROP TABLE IF EXISTS public.formato_lienzo;
DROP TABLE IF EXISTS public.cliente;
DROP TABLE IF EXISTS public.estado_comision;
DROP TABLE IF EXISTS public.opcion_clasificacion;
DROP TABLE IF EXISTS public.categoria_clasificacion;


DROP TABLE IF EXISTS public.metodo_pago;
DROP TABLE IF EXISTS public.red_social;
DROP TABLE IF EXISTS public.usuario;

DROP SEQUENCE IF EXISTS public.seq_com;
DROP SEQUENCE IF EXISTS public.seq_cli;

CREATE SEQUENCE public.seq_com START 1;
CREATE SEQUENCE public.seq_cli START 1;

CREATE TABLE public.usuario (
  id_usuario bigint GENERATED ALWAYS AS IDENTITY NOT NULL,
  username text NOT NULL UNIQUE,
  hash_pass text NOT NULL,
  CONSTRAINT usuario_pkey PRIMARY KEY (id_usuario)
);

CREATE TABLE public.red_social(
  id_red_social bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  desc_red_social text NOT NULL
  
);

CREATE TABLE public.metodo_pago(
  id_metodo_pago bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  desc_metodo_pago text NOT NULL
);

CREATE TABLE public.categoria_clasificacion(
  id_categoria bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  nombre_categoria text NOT NULL,
  es_sistema boolean NOT NULL
);

CREATE TABLE public.opcion_clasificacion(
  id_opcion bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  desc_opcion text NOT NULL,
  precio_fijo numeric(8,2) NOT NULL,
  multiplicador numeric(8,2) DEFAULT 1 NOT NULL,
  id_categoria bigint CONSTRAINT FK_OPC_CAT REFERENCES public.categoria_clasificacion(id_categoria) ON DELETE CASCADE
);


CREATE TABLE public.estado_comision(
  id_estado bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  desc_estado text NOT NULL
);

CREATE TABLE public.cliente(
  id_cliente text PRIMARY KEY DEFAULT('CLI-' || LPAD(nextval('public.seq_cli')::text, 5, '0')),
  nombre_cliente text NOT NULL,
  es_vip boolean NOT NULL DEFAULT FALSE,
  mail text DEFAULT 'No entregado'

);

CREATE TABLE public.cliente_red_social(
  id_cliente text CONSTRAINT FK_ID_CLIENTE REFERENCES public.cliente(id_cliente) ON DELETE CASCADE,
  id_red_social bigint CONSTRAINT FK_ID_RED_SOCIAL REFERENCES public.red_social(id_red_social),
  usuario_red_social text NOT NULL,
  CONSTRAINT PK_CLIENTE_RED PRIMARY KEY (id_cliente,id_red_social)
);

CREATE TABLE public.formato_lienzo(
  id_formato_lienzo bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  desc_formato_lienzo text NOT NULL
);

CREATE TABLE public.formato_archivo(
  id_formato_archivo bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  desc_formato_archivo text NOT NULL
);







CREATE TABLE public.comision (
  id_comision text PRIMARY KEY DEFAULT('COMM-' || LPAD(nextval('public.seq_com')::text, 5, '0')),
  titulo_comision text NOT NULL,
  desc_comision text NOT NULL,
  cant_personaje bigint NOT NULL,
  fec_inic_comision date NOT NULL DEFAULT CURRENT_DATE,
  fec_entrega_estimada date,
  fec_entrega_final date,
  precio_historico numeric(10,2),
  id_usuario bigint NOT NULL,
  id_cliente text NOT NULL,
  id_formato_lienzo bigint NOT NULL,
  id_estado bigint NOT NULL,
  CONSTRAINT FK_COM_ID_USUARIO FOREIGN KEY (id_usuario) REFERENCES public.usuario(id_usuario),
  CONSTRAINT FK_COM_ID_CLIENTE FOREIGN KEY (id_cliente) REFERENCES public.cliente(id_cliente),
  CONSTRAINT FK_COM_ID_FOR_LIENZO FOREIGN KEY (id_formato_lienzo) REFERENCES public.formato_lienzo(id_formato_lienzo),
  CONSTRAINT FK_COM_ID_ESTADO FOREIGN KEY (id_estado) REFERENCES public.estado_comision(id_estado)
);

CREATE TABLE public.ilustracion(
  id_comision text CONSTRAINT FK_ILUSTRACION_COM REFERENCES public.comision(id_comision) ON DELETE CASCADE,
  resolucion_dpi bigint NOT NULL,
  CONSTRAINT PK_ID_ILUSTRACION PRIMARY KEY (id_comision)
);

CREATE TABLE public.animacion(
  id_comision text CONSTRAINT FK_ANIMACION_COM REFERENCES public.comision(id_comision) ON DELETE CASCADE,
  duracion_animacion bigint NOT NULL,
  fps bigint NOT NULL,
  es_loop boolean,
  es_clean_up boolean,
  CONSTRAINT PK_ID_ANIMACION PRIMARY KEY (id_comision)
);

CREATE TABLE public.referencia_comision(
  id_referencia bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  id_comision text NOT NULL CONSTRAINT FK_ID_REFERENCIA REFERENCES public.comision(id_comision) ON DELETE CASCADE,
  url_referencia text NOT NULL,
  desc_referencia text
  
);

CREATE TABLE public.comision_formato (
  id_comision text NOT NULL CONSTRAINT FK_COM_FOR_ID_COM REFERENCES public.comision(id_comision) ON DELETE CASCADE,
  id_formato_archivo bigint NOT NULL CONSTRAINT FK_COM_FOR_ID_FOR REFERENCES public.formato_archivo(id_formato_archivo),
  CONSTRAINT PK_COMISION_FORMATO PRIMARY KEY (id_comision, id_formato_archivo)
);

CREATE TABLE public.abono_comision (
  id_abono bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  id_comision text NOT NULL CONSTRAINT FK_ABO_COM_ID_COM REFERENCES public.comision(id_comision) ON DELETE CASCADE,
  id_metodo_pago bigint NOT NULL CONSTRAINT FK_ABO_COM_ID_MET REFERENCES public.metodo_pago(id_metodo_pago),
  monto numeric(10,2) NOT NULL,
  fec_abono date NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE public.comision_clasificacion (
  id_comision text NOT NULL CONSTRAINT FK_COM_CLAS_ID_COM REFERENCES public.comision(id_comision) ON DELETE CASCADE,
  id_opcion bigint NOT NULL CONSTRAINT FK_COM_CLAS_ID_OP REFERENCES public.opcion_clasificacion(id_opcion),
  CONSTRAINT PK_COM_CLAS PRIMARY KEY (id_comision,id_opcion)
);

CREATE TABLE public.alt_comision(
  id_alt bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  desc_alt text NOT NULL,
  precio_alt numeric(8,2) NOT NULL,
  esta_terminado boolean NOT NULL,
  id_comision text NOT NULL CONSTRAINT FK_ALT_COM REFERENCES public.comision(id_comision) ON DELETE CASCADE
);
