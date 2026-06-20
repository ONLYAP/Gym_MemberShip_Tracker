package com.gym.management.service;

import com.gym.management.exception.ResourceNotFoundException;
import com.gym.management.model.MembershipPlan;
import com.gym.management.repository.MembershipPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MembershipPlanService {

    private final MembershipPlanRepository planRepository;

    public List<MembershipPlan> getAllPlans() {
        return planRepository.findAll();
    }

    public List<MembershipPlan> getActivePlans() {
        return planRepository.findByIsActiveTrueOrderByPriceAsc();
    }

    public MembershipPlan getPlanById(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found with id: " + id));
    }

    public MembershipPlan createPlan(MembershipPlan plan) {
        if (plan.getIsActive() == null) {
            plan.setIsActive(true);
        }
        return planRepository.save(plan);
    }

    public MembershipPlan updatePlan(Long id, MembershipPlan planDetails) {
        MembershipPlan plan = getPlanById(id);
        plan.setPlanName(planDetails.getPlanName());
        plan.setDurationDays(planDetails.getDurationDays());
        plan.setPrice(planDetails.getPrice());
        plan.setDescription(planDetails.getDescription());
        plan.setIsActive(planDetails.getIsActive());
        return planRepository.save(plan);
    }

    public void deactivatePlan(Long id) {
        MembershipPlan plan = getPlanById(id);
        plan.setIsActive(false);
        planRepository.save(plan);
    }

    public void deletePlan(Long id) {
        MembershipPlan plan = getPlanById(id);
        planRepository.delete(plan);
    }

}
