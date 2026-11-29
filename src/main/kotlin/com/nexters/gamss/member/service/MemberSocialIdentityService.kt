package com.nexters.gamss.member.service

import com.nexters.gamss.member.repository.MemberSocialIdentityRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

/**
 * 회원과 쿼터 주체의 매핑을 관리한다. 쓰는 쪽은 로그인(auth), 읽는 쪽은 한도 판정(tokenlimit)이고
 * 둘 다 이미 member 에 의존하므로 여기 둔다.
 */
@Service
class MemberSocialIdentityService(
    private val repository: MemberSocialIdentityRepository,
    private val subjectKeyGenerator: SubjectKeyGenerator,
) {
    /**
     * 이 회원의 매핑을 보장한다. 로그인마다 불러도 되도록 멱등하다 - 이 기능 배포 전에 가입한
     * 회원도 다음 로그인에 매핑을 얻는다.
     *
     * 부르는 쪽 트랜잭션에 그대로 참여한다. 로그인이 뒤에서 실패하면 회원 행과 함께 롤백되므로
     * 없는 회원을 가리키는 매핑이 남지 않는다([MemberSocialIdentityRepository.upsert]).
     */
    fun ensureMapped(
        memberId: Long,
        provider: String,
        providerId: String,
    ) {
        repository.upsert(memberId, subjectKeyGenerator.generate(provider, providerId))
    }

    /** 이 회원의 쿼터 주체 키. 매핑이 없으면(기동 백필 실패 등) null 이고, 다음 로그인에 채워진다. */
    fun subjectKeyOf(memberId: Long): String? = repository.findByIdOrNull(memberId)?.subjectKey

    /**
     * 주체마다 지금 연결된 회원. 탈퇴하면 매핑을 지우므로 탈퇴한 회원의 주체는 빠진다. 재가입하면 같은 주체가 새 회원에
     * 붙으므로 그 회원이 나온다. subject_key 는 유니크가 아니라서 회원이 여럿 나오면 가장 최근 회원을 고른다.
     */
    fun memberIdsOf(subjectKeys: Collection<String>): Map<String, Long> {
        if (subjectKeys.isEmpty()) {
            return emptyMap()
        }
        return repository
            .findBySubjectKeyIn(subjectKeys)
            .groupBy { it.subjectKey }
            .mapValues { (_, identities) -> identities.maxOf { it.memberId } }
    }
}
