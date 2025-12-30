package com.example.gita.kafka;

import com.example.gita.config.KafkaConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.requestreply.RequestReplyFuture;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class GitaProducer {

    @Autowired
    private ReplyingKafkaTemplate<String, String, String> replyingKafkaTemplate;

    public String sendRequest() throws ExecutionException, InterruptedException, TimeoutException {
        ProducerRecord<String, String> record = new ProducerRecord<>(KafkaConfig.REQUEST_TOPIC, "GET_RANDOM_VERSE");
        record.headers().add(new RecordHeader(KafkaHeaders.REPLY_TOPIC, KafkaConfig.REPLY_TOPIC.getBytes()));

        RequestReplyFuture<String, String, String> future = replyingKafkaTemplate.sendAndReceive(record);

        // Wait for reply
        SendResult<String, String> sendResult = future.getSendFuture().get(10, TimeUnit.SECONDS);
        return future.get(10, TimeUnit.SECONDS).value();
    }
}
