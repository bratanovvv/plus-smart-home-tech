package ru.yandex.practicum.kafka.serializer;

import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.specific.SpecificDatumWriter;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Serializer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class GeneralAvroSerializer implements Serializer<SpecificRecordBase> {

    private final EncoderFactory encoderFactory = EncoderFactory.get();
    private final ThreadLocal<BinaryEncoder> encoderCache = ThreadLocal.withInitial(() -> null);

    @Override
    public byte[] serialize(String topic, SpecificRecordBase data) {
        if (data == null) {
            return null;
        }
        try (ByteArrayOutputStream stream = new ByteArrayOutputStream()) {
            BinaryEncoder encoder = encoderFactory.binaryEncoder(stream, encoderCache.get());
            new SpecificDatumWriter<SpecificRecordBase>(data.getSchema()).write(data, encoder);
            encoder.flush();
            encoderCache.set(encoder);
            return stream.toByteArray();
        } catch (IOException e) {
            encoderCache.remove();
            throw new SerializationException("Ошибка сериализации Avro-события для топика " + topic, e);
        }
    }
}
