package com.ankit.employee_service.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import com.ankit.employee_service.entity.Employee;
import com.ankit.employee_service.model.DepartmentCreateResponse;
import com.ankit.employee_service.model.EmployeeCreateRequest;
import com.ankit.employee_service.model.EmployeeResponse;
import com.ankit.employee_service.model.EmployeeWithDepartment;
import com.ankit.employee_service.repository.EmployeeRepository;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.client.WebClient.Builder;

@Service
@Validated
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    private final WebClient webClient;

    private final EmployeeRepository employeeRepository;

    private final ModelMapper modelMapper;

    private final RestClient restClient;

    private final RestTemplate restTemplate;

    @Value("${deployment-service-host-url}")
    private String deploymentServiceHostUrl;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, ModelMapper modelMapper,
            @Qualifier("loadBalancedRestClientBuilder") RestClient.Builder restClientBuilder,
            @Qualifier("loadBalancedWebClientBuilder") WebClient.Builder webClientBuilder,
            RestTemplate restTemplate) {
        this.employeeRepository = employeeRepository;
        this.modelMapper = modelMapper;
        this.restClient = restClientBuilder.baseUrl("http://DEPARTMENT-SERVICE").build();
        this.webClient = webClientBuilder.build();
        this.restTemplate = restTemplate;
    }

    @Override
    public EmployeeResponse createEmployee(@Valid EmployeeCreateRequest employeeCreateRequest) {
        Employee empReq = modelMapper.map(employeeCreateRequest, Employee.class);
        // FORCE the ID to be null so Hibernate knows it must perform an INSERT
        empReq.setId(null);
        System.out.println("Saving data");
        var savedEmployee = employeeRepository.save(empReq);
        System.out.println("Employee saved");
        return modelMapper.map(savedEmployee, EmployeeResponse.class);
    }

    @Override
    public EmployeeResponse getEmployeeById(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .map(e -> modelMapper.map(e, EmployeeResponse.class))
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + employeeId));

    }

    @Override
    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(e -> modelMapper.map(e, EmployeeResponse.class))
                .toList();
    }

    @Override
    public String deleteByEmployeeId(Long employeeId) {
        employeeRepository.deleteById(employeeId);
        return "Employee with id: " + employeeId + " deleted successfully.";
    }

    @Override
    public List<EmployeeWithDepartment> getEmployeeWithDepartment() {
        List<EmployeeWithDepartment> employeeList = employeeRepository.findAll().stream()
                .map(e -> modelMapper.map(e, EmployeeWithDepartment.class))
                .toList();
        // Solution1
        setDepartmentInformationByIndividualCalls(employeeList);
        return employeeList;
        // Solution 2

        // return getEmployeesByMakingBatchRequests(employeeList);

    }

    private List<EmployeeWithDepartment> getEmployeesByMakingBatchRequests(List<EmployeeWithDepartment> employeeList) {

        log.info("Batch Call");
        List<Long> departmentIds = employeeList.stream().map(emp -> emp.getDepartmentId()).toList();
        @Nullable
        List<DepartmentCreateResponse> departments = restClient.post()
                .uri(deploymentServiceHostUrl + "/api/department/batch")
                .body(departmentIds)
                .retrieve()
                .body(new ParameterizedTypeReference<List<DepartmentCreateResponse>>() {

                });
        if (departments == null) {
            departments = new ArrayList<>();
        }
        Map<Long, DepartmentCreateResponse> departmentMap = departments.stream()
                .collect(Collectors.toMap(DepartmentCreateResponse::getDepartmentId, Function.identity()));

        return employeeList.stream()
                .map(emp -> {
                    emp.setDepartmentCreateResponse(departmentMap.get(emp.getDepartmentId()));
                    return emp;
                }).toList();
    }

    private void setDepartmentInformationByIndividualCalls(List<EmployeeWithDepartment> employeeList) {
        employeeList.stream().forEach(emp -> {
            @Nullable
            DepartmentCreateResponse dpt = getDptUsingWebClient(emp);
            // DepartmentCreateResponse dpt = getDptUsingRestClient(emp);
            // DepartmentCreateResponse dpt = getDptUsingRestTemplate(emp);
            emp.setDepartmentCreateResponse(dpt);
        });
    }

    private @Nullable DepartmentCreateResponse getDptUsingWebClient(EmployeeWithDepartment emp) {
        return webClient.get()
                .uri(deploymentServiceHostUrl + "/api/department/" + emp.getDepartmentId())
                .retrieve()
                .bodyToMono(DepartmentCreateResponse.class)
                .block();
    }

    private @Nullable DepartmentCreateResponse getDptUsingRestClient(EmployeeWithDepartment emp) {
        log.info("Rest Client call");
        return restClient.get()
                .uri(deploymentServiceHostUrl + "/api/department/" + emp.getDepartmentId())
                .retrieve()
                .body(DepartmentCreateResponse.class);

    }

    private @Nullable DepartmentCreateResponse getDptUsingRestTemplate(EmployeeWithDepartment emp) {
        log.info("Rest Template call");
        return restTemplate.getForObject(deploymentServiceHostUrl + "/api/department/" + emp.getDepartmentId(),
                DepartmentCreateResponse.class);

    }

}
