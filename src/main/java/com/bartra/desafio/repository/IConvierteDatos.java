package com.bartra.desafio.repository;

public interface IConvierteDatos {
    <T> T obenerDatos(String json, Class<T> clase);
}
