package ru.yandex.practicum.collector.common.mapper;

import org.apache.avro.specific.SpecificRecordBase;

/**
 * Маппер JSON-события в Avro-запись.
 *
 * @param <E> тип входящего JSON-события
 * @param <A> тип Avro-записи
 */
public interface EventMapper<E, A extends SpecificRecordBase> {

    A map(E event);
}
