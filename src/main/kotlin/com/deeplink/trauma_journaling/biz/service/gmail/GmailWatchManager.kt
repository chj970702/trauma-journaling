package com.deeplink.trauma_journaling.biz.service.gmail

import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import com.deeplink.trauma_journaling.common.logger

@Component
class GmailWatchManager(
        private val watchService: GmailWatchSVC,
        // private val historyStateRepo: HistoryStateRepo
) : ApplicationRunner {

    private val log = logger()
    // 서버 기동 시 호출
    override fun run(args: ApplicationArguments) {
        val res = watchService.startWatch()
        log.info("historyId: {} expiration: {}", res.historyId, res.expiration)
        // TODO: DB 저장
        // historyStateRepo.save(res.historyId, res.expiration)
    }

    // watch 호출해서 감시 등록하면 만료가 최대 7일
    // 하루 1회 갱신
    @Scheduled(cron = "0 0 3 * * *")
    fun renewWatchDaily() {
        val res = watchService.startWatch()
        log.info("historyId: {} expiration: {}", res.historyId, res.expiration)
        // TODO: DB 저장
        // historyStateRepo.save(res.historyId, res.expiration)
    }

}